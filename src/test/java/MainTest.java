import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for docs/14-email-spam-filter (1).md using the existing rule-based model.
 * Verdicts: 0 = legitimate, 1 = review, 2 = spam.
 * Run this class in IntelliJ, or run mvn test from the project root.
 */
@Execution(ExecutionMode.SAME_THREAD)
class MainTest {
    private static final Path DATA = Path.of("data");
    private static final Path TRAIN = DATA.resolve("train");
    private static final double DELTA = 1.0e-12;

    private static EmailSpamFilter fixtureFilter() throws IOException {
        EmailSpamFilter filter = new EmailSpamFilter(50, 0.01, 2);
        filter.addSuspiciousWord(Files.readString(DATA.resolve("config/susWordsData.txt")));
        return filter;
    }

    private static String readFixture(String relativePath) throws IOException {
        return Files.readString(DATA.resolve(relativePath));
    }

    @FunctionalInterface
    private interface OutputAction {
        void run() throws IOException;
    }

    // Restore stdout even if an assertion or the application throws.
    private static String captureOutput(OutputAction action) throws IOException {
        PrintStream original = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(captured);
            action.run();
        } finally {
            System.setOut(original);
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Nested
    class TextProcessingTests {
        private final TextProcessor processor = new TextProcessor();

        @Test
        void normalizesCaseAndSeparatesPunctuationNumbersAndWhitespace() {
            assertArrayEquals(new String[]{"subject", "free", "gift", "claim", "now"},
                    processor.process("Subject: FREE gift!!!\nClaim_123_NOW\t"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " \t\r\n", "12345 !!! ___", "\u4f60\u597d"})
        void inputWithoutEnglishLettersHasNoTokens(String input) {
            assertArrayEquals(new String[0], processor.process(input));
        }

        @Test
        void preservesRepeatedTokensAndTheirOrder() {
            assertArrayEquals(new String[]{"free", "free", "offer", "free"},
                    processor.process("FREE free offer free"));
        }

        @Test
        void keepsStopWordsAndWordEndingsRatherThanStemming() {
            assertArrayEquals(new String[]{"the", "offers", "offering"},
                    processor.process("the offers offering"));
        }

        @Test
        void normalizationDoesNotDependOnDefaultLocale() {
            Locale original = Locale.getDefault();
            try {
                Locale.setDefault(Locale.forLanguageTag("tr-TR"));
                assertArrayEquals(new String[]{"limited", "information"},
                        processor.process("LIMITED INFORMATION"));
            } finally {
                Locale.setDefault(original);
            }
        }
    }

    @Nested
    class BloomFilterTests {
        @Test
        void capacityAndTargetRateDetermineFilterParameters() {
            BloomFilter filter = new BloomFilter(50, 0.01);
            assertAll(
                    () -> assertEquals(50, filter.getExpectedItems()),
                    () -> assertEquals(0.01, filter.getFalsePositiveRate(), DELTA),
                    () -> assertEquals(480, filter.getNumBits()),
                    () -> assertEquals(7, filter.getNumHashFunctions()),
                    () -> assertTrue(filter.getBitarray().isEmpty()));
        }

        @Test
        void emptyFilterRejectsUnseenToken() {
            assertFalse(new BloomFilter(50, 0.01).lookup("unseen"));
        }

        @Test
        void allInsertedTokensRemainPresent() {
            BloomFilter filter = new BloomFilter(500, 0.01);
            for (int i = 0; i < 500; i++) {
                filter.add("synthetic-token-" + i);
            }
            for (int i = 0; i < 500; i++) {
                String token = "synthetic-token-" + i;
                assertTrue(filter.lookup(token), "False negative for " + token);
            }
        }

        @Test
        void sameTokensProduceSameBitsAndDuplicateInsertionIsIdempotent() {
            BloomFilter first = new BloomFilter(50, 0.01);
            BloomFilter second = new BloomFilter(50, 0.01);
            first.add("prize");
            first.add("free");
            first.add("prize");
            second.add("free");
            second.add("prize");
            assertEquals(second.getBitarray(), first.getBitarray());
            assertTrue(first.lookup("prize"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void insertionAndLookupRejectMissingTokens(String word) {
            BloomFilter filter = new BloomFilter(50, 0.01);
            assertThrows(IllegalArgumentException.class, () -> filter.add(word));
            assertThrows(IllegalArgumentException.class, () -> filter.lookup(word));
        }

        @Test
        void deliberatelySaturatedFilterDemonstratesAFalsePositive() {
            // One bit and one hash: inserting any token fills the whole filter.
            BloomFilter filter = new BloomFilter(1, 0.9);
            assertEquals(1, filter.getNumBits());
            assertFalse(filter.lookup("meeting"));
            filter.add("prize");
            assertTrue(filter.lookup("prize"));
            assertTrue(filter.lookup("meeting"), "A Bloom match does not prove membership");
        }

        @Test
        void largerCapacityReducesMeasuredFalsePositivesForFixedWorkload() {
            BloomFilter saturated = new BloomFilter(1, 0.9);
            BloomFilter roomy = new BloomFilter(500, 0.001);
            saturated.add("prize");
            roomy.add("prize");
            long saturatedMatches = IntStream.range(0, 1000)
                    .filter(i -> saturated.lookup("unseen-" + i)).count();
            long roomyMatches = IntStream.range(0, 1000)
                    .filter(i -> roomy.lookup("unseen-" + i)).count();
            assertTrue(roomy.getNumBits() > saturated.getNumBits());
            assertEquals(1000, saturatedMatches);
            assertTrue(roomyMatches < saturatedMatches);
            // Do not demand zero false positives or an exact probabilistic rate.
        }
    }

    @Nested
    class ClassifierTests {
        @ParameterizedTest
        @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
        void thresholdMustBePositive(int threshold) {
            assertThrows(IllegalArgumentException.class, () -> new Classifier(threshold));
        }

        @ParameterizedTest
        @NullAndEmptySource
        void insertionAndLookupRejectMissingTokens(String word) {
            Classifier classifier = new Classifier(2);
            assertThrows(IllegalArgumentException.class, () -> classifier.add(word));
            assertThrows(IllegalArgumentException.class, () -> classifier.lookup(word));
        }

        @Test
        void membershipIsCaseInsensitiveAndCountsRepeatedMatches() {
            Classifier classifier = new Classifier(2);
            classifier.add("FREE");
            classifier.lookup("free");
            classifier.lookup("Free");
            classifier.lookup("unseen");
            assertEquals(2, classifier.getSusWordCounter());
            assertThrows(IllegalArgumentException.class, () -> classifier.add("free"));
        }

        @ParameterizedTest(name = "threshold={0}, matches={1}, verdict={2}")
        @CsvSource({"2,0,0", "2,1,1", "2,2,1", "2,3,1", "2,4,2",
                "20,17,0", "20,18,1", "20,20,1", "20,22,1", "20,23,2",
                "1,0,1", "1,2,1", "1,3,2"})
        void checksBothInclusiveReviewBoundaries(int threshold, int matches, int expected) {
            Classifier classifier = new Classifier(threshold);
            classifier.add("free");
            for (int i = 0; i < matches; i++) {
                classifier.lookup("free");
            }
            assertEquals(expected, classifier.verdict());
            assertEquals(0, classifier.getSusWordCounter(), "Every verdict resets the count");
        }

        @Test
        void verdictResetsCountButKeepsVocabulary() {
            Classifier classifier = new Classifier(2);
            classifier.add("free");
            for (int i = 0; i < 4; i++) {
                classifier.lookup("free");
            }
            assertEquals(2, classifier.verdict());
            assertEquals(0, classifier.verdict());
            classifier.lookup("free");
            assertEquals(1, classifier.getSusWordCounter());
        }
    }

    @Nested
    class ConfusionMatrixTests {
        private ConfusionMatrix mixedResults() {
            ConfusionMatrix matrix = new ConfusionMatrix();
            matrix.process(2, "spam");
            matrix.process(2, "SPAM");
            matrix.process(0, "legitimate");
            matrix.process(2, "legitimate");
            matrix.process(0, "spam");
            matrix.process(1, "spam");
            matrix.process(1, "legitimate");
            return matrix;
        }

        @Test
        void countsEveryOutcomeAndExcludesReviewsFromMetrics() {
            ConfusionMatrix matrix = mixedResults();
            assertAll(
                    () -> assertEquals(2, matrix.getTruePositives()),
                    () -> assertEquals(1, matrix.getTrueNegatives()),
                    () -> assertEquals(1, matrix.getFalsePositives()),
                    () -> assertEquals(1, matrix.getFalseNegatives()),
                    () -> assertEquals(2, matrix.getReviewCount()),
                    () -> assertEquals(3.0 / 5.0, matrix.getAccuracy(), DELTA),
                    () -> assertEquals(2.0 / 3.0, matrix.getPrecision(), DELTA),
                    () -> assertEquals(2.0 / 3.0, matrix.recall(), DELTA));
        }

        @Test
        void metricsRejectUndefinedDenominators() {
            ConfusionMatrix matrix = new ConfusionMatrix();
            matrix.process(1, "spam");
            assertThrows(IllegalStateException.class, matrix::getAccuracy);
            assertThrows(IllegalStateException.class, matrix::getPrecision);
            assertThrows(IllegalStateException.class, matrix::recall);
            matrix.process(0, "legitimate");
            assertEquals(1.0, matrix.getAccuracy(), DELTA);
            assertThrows(IllegalStateException.class, matrix::getPrecision);
            assertThrows(IllegalStateException.class, matrix::recall);
        }

        @Test
        void wrongPredictionsProduceZeroMetrics() {
            ConfusionMatrix matrix = new ConfusionMatrix();
            matrix.process(2, "legitimate");
            matrix.process(0, "spam");
            assertEquals(0.0, matrix.getAccuracy(), DELTA);
            assertEquals(0.0, matrix.getPrecision(), DELTA);
            assertEquals(0.0, matrix.recall(), DELTA);
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"unknown", "review", " spam "})
        void rejectsInvalidTruthWithoutRecordingAnEmail(String truth) throws IOException {
            ConfusionMatrix matrix = mixedResults();
            String before = captureOutput(matrix::summary);
            assertThrows(IllegalArgumentException.class, () -> matrix.process(2, truth));
            assertEquals(before, captureOutput(matrix::summary));
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 3, Integer.MAX_VALUE})
        void rejectsInvalidPredictionWithoutRecordingAnEmail(int prediction) throws IOException {
            ConfusionMatrix matrix = mixedResults();
            String before = captureOutput(matrix::summary);
            assertThrows(IllegalStateException.class, () -> matrix.process(prediction, "spam"));
            assertEquals(before, captureOutput(matrix::summary));
        }

        @Test
        void wipeClearsOutcomeCountersAndMetrics() {
            ConfusionMatrix matrix = mixedResults();
            matrix.wipeCounters();
            assertAll(
                    () -> assertEquals(0, matrix.getTruePositives()),
                    () -> assertEquals(0, matrix.getTrueNegatives()),
                    () -> assertEquals(0, matrix.getFalsePositives()),
                    () -> assertEquals(0, matrix.getFalseNegatives()),
                    () -> assertEquals(0, matrix.getReviewCount()),
                    () -> assertThrows(IllegalStateException.class, matrix::getAccuracy),
                    () -> assertThrows(IllegalStateException.class, matrix::getPrecision),
                    () -> assertThrows(IllegalStateException.class, matrix::recall));
        }

        @Test
        void wipeStartsANewSummaryWithoutCarryingOverOldEmailTotals() throws IOException {
            ConfusionMatrix matrix = mixedResults();
            matrix.wipeCounters();
            matrix.process(2, "spam");
            matrix.process(0, "legitimate");
            String summary = captureOutput(matrix::summary);
            // Regression test: all totals should describe only the new evaluation.
            assertTrue(summary.contains("Total emails processed: 2"), summary);
            assertTrue(summary.contains("Automatically classified: 2"), summary);
        }
    }

    @Nested
    class EmailFilteringTests {
        @ParameterizedTest(name = "{0} -> {1}")
        @CsvSource({"train/legitimate/L1.txt,0", "train/legitimate/L2.txt,0", "train/legitimate/L3.txt,1",
                "train/legitimate/L4.txt,0", "train/legitimate/L5.txt,0", "train/spam/S1.txt,2",
                "train/spam/S2.txt,2", "train/spam/S3.txt,2", "train/spam/S4.txt,2", "train/spam/S5.txt,1",
                "edge-cases/RepeatedTokens.txt,2", "edge-cases/UnseenTokens.txt,0",
                "edge-cases/MixedCaseAndPunctuation.txt,2", "edge-cases/ReviewBoundary.txt,1",
                "edge-cases/MisleadingLegitimate.txt,2", "edge-cases/MisleadingSpam.txt,0"})
        void classifiesLocalFixturesUsingExistingRules(String fixture, int expected) throws IOException {
            EmailSpamFilter filter = fixtureFilter();
            captureOutput(() -> assertEquals(expected, filter.processEmail(readFixture(fixture))));
        }

        @Test
        void rejectsExistingEmptyEmailFixture() throws IOException {
            EmailSpamFilter filter = fixtureFilter();
            assertThrows(IllegalArgumentException.class,
                    () -> filter.processEmail(readFixture("edge-cases/EmptyEmail.txt")));
        }

        @ParameterizedTest
        @ValueSource(strings = {" \t\n", "123 $$$ !!!"})
        void nonemptyMessagesWithoutTokensAreLegitimate(String email) throws IOException {
            captureOutput(() -> assertEquals(0, fixtureFilter().processEmail(email)));
        }

        @Test
        void suspiciousVocabularyIsNormalizedBeforeMembershipChecks() throws IOException {
            EmailSpamFilter filter = new EmailSpamFilter(50, 0.01, 2);
            filter.addSuspiciousWord("PRIZE, FREE! GIFT\nWINNER");
            captureOutput(() -> assertEquals(2, filter.processEmail("Prize FREE gift winner!")));
        }

        @Test
        void bloomFalsePositivesAloneCannotMakeAnEmailSpam() throws IOException {
            EmailSpamFilter filter = new EmailSpamFilter(1, 0.9, 2);
            filter.addSuspiciousWord("prize");
            // Every token passes this one-bit Bloom filter; only exact matches count.
            captureOutput(() -> {
                assertEquals(0, filter.processEmail("meeting schedule project tomorrow"));
                assertEquals(2, filter.processEmail("prize prize prize prize"));
            });
        }

        @Test
        void sequentialEmailsDoNotShareSuspiciousWordCounts() throws IOException {
            EmailSpamFilter filter = fixtureFilter();
            captureOutput(() -> {
                assertEquals(2, filter.processEmail("free free free free"));
                assertEquals(0, filter.processEmail("meeting tomorrow"));
                assertEquals(1, filter.processEmail("free"));
                assertEquals(0, filter.processEmail("meeting tomorrow"));
            });
        }

        @Test
        void misleadingFixturesExposeFalsePositivesAndFalseNegatives() throws IOException {
            EmailSpamFilter filter = fixtureFilter();
            ConfusionMatrix matrix = new ConfusionMatrix();
            captureOutput(() -> {
                matrix.process(filter.processEmail(readFixture("edge-cases/MisleadingLegitimate.txt")),
                        "legitimate");
                matrix.process(filter.processEmail(readFixture("edge-cases/MisleadingSpam.txt")), "spam");
            });
            assertEquals(1, matrix.getFalsePositives(), "A vocabulary lesson is legitimate");
            assertEquals(1, matrix.getFalseNegatives(), "Phishing can avoid suspicious vocabulary");
            assertEquals(0.0, matrix.getAccuracy(), DELTA);
        }
    }

    // Keep the original correctness checks on the development fixtures.
    static Stream<Path> trainingEmails() throws IOException {
        try (Stream<Path> legitimate = Files.list(TRAIN.resolve("legitimate"));
             Stream<Path> spam = Files.list(TRAIN.resolve("spam"))) {
            return Stream.concat(legitimate, spam).filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".txt"))
                    .sorted().toList().stream();
        }
    }

    @ParameterizedTest(name = "labeled fixture: {0}")
    @MethodSource("trainingEmails")
    void trainingEmailsAreCorrectlyClassifiedOrSentForReview(Path path) throws IOException {
        EmailSpamFilter filter = fixtureFilter();
        int expected = path.getParent().getFileName().toString().equals("spam") ? 2 : 0;
        captureOutput(() -> {
            int verdict = filter.processEmail(Files.readString(path));
            assertTrue(verdict == expected || verdict == 1,
                    () -> path + " was misclassified with verdict " + verdict);
        });
    }

    @Test
    void presentationTrainingCasePreservesTheOriginalDemoMetrics() throws IOException {
        String output = captureOutput(() -> new Main().evaluateDataset(TRAIN));
        assertAll(
                () -> assertTrue(output.contains("Total emails processed: 10"), output),
                () -> assertTrue(output.contains("Automatically classified: 8"), output),
                () -> assertTrue(output.contains("Review: 2"), output),
                () -> assertTrue(output.contains("True Positive: 4"), output),
                () -> assertTrue(output.contains("True Negatives: 4"), output),
                () -> assertTrue(output.contains("False Positives: 0"), output),
                () -> assertTrue(output.contains("False Negatives: 0"), output),
                () -> assertTrue(output.contains("Accuracy: 1.0"), output),
                () -> assertTrue(output.contains("Precision: 1.0"), output),
                () -> assertTrue(output.contains("Recall: 1.0"), output));
    }

    @Test
    void presentationNormalCaseReportsOnlyHeldOutTestMetrics() throws IOException {
        String output = captureOutput(() -> new Main().testNormalCase());
        assertAll(
                () -> assertTrue(output.contains("Evaluating test dataset"), output),
                () -> assertTrue(output.contains("Total emails processed: 10"), output),
                () -> assertTrue(output.contains("Automatically classified: 8"), output),
                () -> assertTrue(output.contains("Review: 2"), output),
                () -> assertTrue(output.contains("True Positive: 3"), output),
                () -> assertTrue(output.contains("True Negatives: 3"), output),
                () -> assertTrue(output.contains("False Positives: 1"), output),
                () -> assertTrue(output.contains("False Negatives: 1"), output),
                () -> assertTrue(output.contains("Accuracy: 0.75"), output),
                () -> assertTrue(output.contains("Precision: 0.75"), output),
                () -> assertTrue(output.contains("Recall: 0.75"), output));
    }

    @Test
    void presentationEdgeCaseReportsEmptyEmailAndContinuesWithoutMetrics() throws IOException {
        String output = captureOutput(() -> new Main().testEdgeCase());
        int rejection = output.indexOf("Rejected empty email: Email is empty");
        assertTrue(rejection >= 0, output);
        try (Stream<Path> files = Files.list(DATA.resolve("edge-cases"))) {
            for (Path path : files.filter(Files::isRegularFile).sorted().toList()) {
                int demonstration = output.indexOf("Edge case " + path.getFileName());
                if (path.getFileName().toString().equals("EmptyEmail.txt")) {
                    assertTrue(demonstration >= 0 && demonstration < rejection, output);
                } else {
                    assertTrue(demonstration > rejection, output);
                }
            }
        }
        assertFalse(output.contains("Total emails processed:"), output);
    }
}

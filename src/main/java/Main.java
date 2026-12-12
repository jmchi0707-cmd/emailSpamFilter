import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.stream.Stream;

public final class Main {
    private static final Path DATA = Path.of("data");

    private EmailSpamFilter fixtureFilter() throws IOException {
        EmailSpamFilter filter = new EmailSpamFilter(50, .01, 2);
        filter.addSuspiciousWord(Files.readString(DATA.resolve("config/susWordsData.txt")));
        return filter;
    }

    public void testNormalCase() throws IOException {
        evaluateDataset(DATA.resolve("test"));
    }

    void evaluateDataset(Path dataset) throws IOException {
        EmailSpamFilter filter = fixtureFilter();
        ConfusionMatrix matrix = new ConfusionMatrix();
        System.out.println("Evaluating " + dataset.getFileName() + " dataset");
        for (String label : new String[]{"legitimate", "spam"}) {
            try (Stream<Path> files = Files.list(dataset.resolve(label))) {
                for (Path path : files.filter(Files::isRegularFile).sorted().toList()) {
                    matrix.process(filter.processEmail(Files.readString(path)), label);
                }
            }
        }
        matrix.summary();
    }

    public void testEdgeCase() throws IOException {
        EmailSpamFilter filter = fixtureFilter();
        try (Stream<Path> files = Files.list(DATA.resolve("edge-cases"))) {
            for (Path path : files.filter(Files::isRegularFile).sorted().toList()) {
                System.out.println("Edge case " + path.getFileName());
                String email = Files.readString(path);
                try {
                    filter.processEmail(email);
                } catch (IllegalArgumentException e) {
                    if (!email.isEmpty()) {
                        throw e;
                    }
                    System.out.println("Rejected empty email: " + e.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        int input;
        Scanner scanner = new Scanner(System.in);
        Main main = new Main();
        do {
            System.out.println("1 Final test | 2 Edge cases | 3 Training/development | 4 Validation");
            input = scanner.nextInt();
        } while (input < 1 || input > 4);
        switch (input) {
            case 1 -> main.testNormalCase();
            case 2 -> main.testEdgeCase();
            case 3 -> main.evaluateDataset(DATA.resolve("train"));
            case 4 -> main.evaluateDataset(DATA.resolve("validation"));
        }
    }
}

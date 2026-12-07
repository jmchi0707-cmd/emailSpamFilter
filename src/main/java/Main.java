

/**
 * Replace this entry point with the CLI for the selected CS 2400 project.
 */
public final class Main {
    private Main() {
        // Utility class.
    }

    public static void main(String[] args) {
        BloomFilter testBloomFilter = new BloomFilter(50,.01);
        testBloomFilter.add("prize");
        testBloomFilter.add("claim");
        Classifier testClassifier = new Classifier(3);
        testClassifier.add("prize");
        testClassifier.add("claim");
        TextProcessor testTextProcessor = new TextProcessor();
        String[] processedEmail = testTextProcessor.process("Claim your prize prize!");
        for(int index = 0; index < processedEmail.length;index++){
            if(testBloomFilter.lookup(processedEmail[index])){
                testClassifier.lookup(processedEmail[index]);
            }

        }
        System.out.println(testClassifier.verdict());

    }
}

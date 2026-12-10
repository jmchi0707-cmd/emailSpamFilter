
public class EmailSpamFilter {
    private final TextProcessor textProcessor;
    private final Classifier classifier;
    private final BloomFilter bloomFilter;
    public EmailSpamFilter(int expectedElements, double targetFalsePositive, int classifierThreshold){
        classifier = new Classifier(classifierThreshold);
        bloomFilter = new BloomFilter(expectedElements,targetFalsePositive);
        textProcessor = new TextProcessor();
    }
    public void addSuspiciousWord(String word){
        String[] susWords = textProcessor.process(word);
        for(String s : susWords){
            classifier.add(s);
            bloomFilter.add(s);
        }
    }
    // 0 - Legitimate
    // 1 - Review
    // 2 - Spam
    public int processEmail(String word){
        if (word.isEmpty()){
            throw new IllegalArgumentException("Email is empty");
        }

        String[] processedEmail = textProcessor.process(word);
        for (String s : processedEmail) {
            if (bloomFilter.lookup(s)) {
                classifier.lookup(s);
            }
        }
        int savedSusWordCount = classifier.getSusWordCounter();
        int verdictInt = classifier.verdict();
        if(verdictInt == 0){
            System.out.println(word);
            System.out.println();
            System.out.println("This email is legitimate");
            System.out.println("Amount of suspicious words in this email is: " + savedSusWordCount);
            System.out.println();
            return verdictInt;
        } else if (verdictInt == 2) {
            System.out.println(word);
            System.out.println();
            System.out.println("This email is Spam");
            System.out.println("Amount of suspicious words in this email is: " + savedSusWordCount);
            System.out.println();
            return verdictInt;
        } else if (verdictInt == 1){
            System.out.println(word);
            System.out.println();
            System.out.println("Uncertain if email is Spam please review");
            System.out.println("Amount of suspicious words in this email is: " + savedSusWordCount);
            System.out.println();
            return verdictInt;
        }
        return -1;
    }


}

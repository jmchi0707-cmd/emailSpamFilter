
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
    public boolean processEmail(String word){
        String[] processedEmail = textProcessor.process(word);
        for (String s : processedEmail) {
            if (bloomFilter.lookup(s)) {
                classifier.lookup(s);
            }
        }
        return classifier.verdict();
    }


}

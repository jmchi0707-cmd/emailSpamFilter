import java.util.HashSet;
import java.util.Locale;

public class Classifier {
    private final HashSet<String> susWords = new HashSet<>();
    private int susWordCounter = 0;
    private int threshold;
    public int getSusWordCounter(){
        return susWordCounter;
    }
    public Classifier(int threshold){
        this.threshold = threshold;
        if(threshold <= 0 ){
            throw new IllegalArgumentException("Threshold must be greater than 0");
        }
    }
    //Expects normalized nonempty tokens from TextProcessor
    public void add(String word) {
        if ((word == null) || word.isEmpty()) {
            throw new IllegalArgumentException("word parameter is null or empty");
        }
        if (susWords.contains(word.toLowerCase(Locale.ROOT))) {
            throw new IllegalArgumentException("word parameter already in classifier");
        }
        susWords.add(word.toLowerCase(Locale.ROOT));
    }
    //Expects normalized nonempty tokens from TextProcessor
    public void lookup(String word){
        if ((word == null) || word.isEmpty()) {
            throw new IllegalArgumentException("word parameter is null or empty");
        }
        if(susWords.contains(word.toLowerCase(Locale.ROOT))){
            susWordCounter++;
        }
    }
    // 0 - Legitimate
    // 1 - Review
    // 2 - Spam
    public int verdict(){
        int thresholdBoundary = Math.max((int)(threshold * 0.1),1);
        if(susWordCounter < (threshold-thresholdBoundary)){
            this.susWordCounter = 0;
            return 0;
        } else if (susWordCounter > (threshold + thresholdBoundary)) {
            this.susWordCounter = 0;
            return 2;
        }
        else{
            this.susWordCounter = 0;
            return 1;
        }
    }
}

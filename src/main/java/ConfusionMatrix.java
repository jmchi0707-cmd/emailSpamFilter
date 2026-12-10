import java.util.Locale;

public class ConfusionMatrix {
    private int falsePositives = 0;
    private int falseNegatives = 0;
    private int truePositives = 0;
    private int trueNegatives = 0;
    private int reviewCount = 0;
    private int totalEmails = 0;
    private int automaticallyClassifiedCounter = 0;
    public int getFalsePositives(){
        return falsePositives;
    }
    public int getFalseNegatives(){
        return falseNegatives;
    }
    public int getTruePositives(){
        return truePositives;
    }
    public int getTrueNegatives(){
        return trueNegatives;
    }
    public int getReviewCount(){
        return reviewCount;
    }
    // 0 - Legitimate
    // 1 - Review
    // 2 - Spam
    public void process(int prediction, String truth){
        int truthNum;
        if(truth == null){
            throw new IllegalArgumentException("truth argument is null");
        }
        truth = truth.toLowerCase(Locale.ROOT);
        if(truth.equals("legitimate")){
            truthNum = 0;
        } else if (truth.equals("spam")) {
            truthNum = 2;
        } else {
            throw new IllegalArgumentException("truth argument is not valid");
        }
        if(prediction == 0 && truthNum == 0){
            trueNegatives++;
            automaticallyClassifiedCounter++;
            totalEmails++;
        } else if (prediction == 2 && truthNum == 2) {
            truePositives++;
            automaticallyClassifiedCounter++;
            totalEmails++;
        } else if (prediction == 0 && truthNum == 2) {
            falseNegatives++;
            automaticallyClassifiedCounter++;
            totalEmails++;
        } else if (prediction == 2 && truthNum == 0) {
            falsePositives++;
            automaticallyClassifiedCounter++;
            totalEmails++;
        } else if(prediction == 1) {
            reviewCount++;
            totalEmails++;
        } else{
            throw new IllegalStateException("Prediction invalid");
        }
    }
    public void wipeCounters(){
        falseNegatives = 0;
        falsePositives = 0;
        trueNegatives = 0;
        truePositives = 0;
        totalEmails = 0;
        automaticallyClassifiedCounter = 0;
        reviewCount = 0;
    }
    public double getAccuracy(){
        double denominator = ((double) trueNegatives + truePositives + falseNegatives + falsePositives);
        if(denominator == 0.0){
            throw new IllegalStateException("No auto classified emails");
        }
        return ((double) (truePositives + trueNegatives)/denominator);
    }
    public double getPrecision(){
        double denominator = truePositives + falsePositives;
        if (denominator == 0) {
            throw new IllegalStateException("Denominator is zero");
        }
        return ((double) truePositives / denominator);
    }
    public double recall(){
        double denominator = truePositives + falseNegatives;
        if (denominator == 0) {
            throw new IllegalStateException("Denominator is zero");
        }
        return truePositives / denominator;
    }
    public void summary(){

        System.out.println("Summary:");
        System.out.println("Total emails processed: " + totalEmails);
        System.out.println("Automatically classified: " + automaticallyClassifiedCounter);
        System.out.println("Review: " + reviewCount);
        System.out.println("True Positive: " + truePositives);
        System.out.println("True Negatives: " + trueNegatives);
        System.out.println("False Positives: " + falsePositives);
        System.out.println("False Negatives: " + falseNegatives);
        System.out.println();
        System.out.println("Stats below are from Automatically classified emails");
        System.out.println("Accuracy: " + this.getAccuracy());
        System.out.println("Precision: " + this.getPrecision());
        System.out.println("Recall: " + this.recall());
    }
}

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.util.Scanner;
import java.io.IOException;
public final class Main {
    public void testNormalCase() throws IOException{
        EmailSpamFilter testSpamFilter = new EmailSpamFilter(50,.01,2);
        Path susWordsPath = Paths.get("data/test/Suswords/susWordsData.txt");
        testSpamFilter.addSuspiciousWord(Files.readString(susWordsPath));
        ConfusionMatrix testConfusionMatrix = new ConfusionMatrix();
        Path legitimateEmailData = Paths.get("data/test/legitimate");

        try(Stream<Path> subPath=Files.list(legitimateEmailData)){
            subPath.filter(Files::isRegularFile).forEach(path -> {
                try {
                    String email = Files.readString(path);
                    testConfusionMatrix.process(testSpamFilter.processEmail(email), "legitimate");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            });
        }catch (IOException a){
            a.printStackTrace();
        }
        Path spamEmailData = Paths.get("data/test/spam");

        try(Stream<Path> subPath=Files.list(spamEmailData)){
            subPath.filter(Files::isRegularFile).forEach(path -> {
                try {
                    String email = Files.readString(path);
                    testConfusionMatrix.process(testSpamFilter.processEmail(email), "spam");
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            });
        }catch (IOException a){
            a.printStackTrace();
        }
        testConfusionMatrix.summary();
    }
    public void testEdgeCase() throws IOException{
        EmailSpamFilter testSpamFilter = new EmailSpamFilter(50,.01,2);
        Path susWordsPath = Paths.get("data/test/Suswords/susWordsData.txt");
        testSpamFilter.addSuspiciousWord(Files.readString(susWordsPath));
        Path emptyEmailDataPath = Paths.get("data/test/EdgeCases/EmptyEmail.txt");
        String email = Files.readString(emptyEmailDataPath);
        testSpamFilter.processEmail(email);
    }
    public static void main(String[] args)throws IOException {
        int input = 0;
        Scanner scanner = new Scanner(System.in);
        Main main = new Main();
        while(input != 1 && input != 2){
            System.out.println("Normal: 1 EdgeCase 2:");
            input = scanner.nextInt();
            if(input == 1){
                main.testNormalCase();
            } else if (input == 2) {
                main.testEdgeCase();
            }
        }
    }
}

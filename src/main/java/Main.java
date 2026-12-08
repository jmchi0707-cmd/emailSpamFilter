import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.io.IOException;
public final class Main {
    public static void main(String[] args)throws IOException {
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
}

import java.util.Arrays;
import java.util.Locale;
import java.util.ArrayList;
public class TextProcessor {
    //Only keeps English letters
    public String[] process(String input){

        String[] returnArray  = input.toLowerCase(Locale.ROOT).split("[^a-z]+");
        ArrayList<String> stringArrayList = new ArrayList<>();

        for(String token : returnArray){
            if(!token.isEmpty()){
                stringArrayList.add(token);
            }
        }
       return stringArrayList.toArray(new String[0]);

    }
}

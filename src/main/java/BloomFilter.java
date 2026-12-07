import java.lang.Math;
import java.util.BitSet;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
public class BloomFilter {
    int expectedItems;
    double falsePositiveRate;
    int numBits;
    int numHashFunctions;
    private final BitSet bitArray;
    public BloomFilter(int expectedItems, double falsePositiveRate){
        this.expectedItems = expectedItems;
        this.falsePositiveRate = falsePositiveRate;
        //Using the functions from StackOverflow
        this.numBits = (int) Math.ceil(-(expectedItems * Math.log(falsePositiveRate)) / (Math.pow(Math.log(2),2)));
        this.numHashFunctions = Math.max(1,(int)Math.round(((double) numBits /expectedItems) * Math.log(2)));
        this.bitArray = new BitSet(numBits);
    }
    // Functions made for testing mostly
    public int getNumBits(){
        return numBits;
    }
    public int getNumHashFunctions(){
        return numHashFunctions;
    }
    public BitSet getBitarray(){
        return bitArray;
    }
    public double getFalsePositiveRate(){
        return falsePositiveRate;
    }
    public int getExpectedItems(){
        return expectedItems;
    }

    public void add(String word){
        if((word == null) || word.isEmpty()){
            throw new IllegalArgumentException("word parameter is null or empty");
        }
        byte[] bytesWord = word.getBytes(StandardCharsets.UTF_8);
        byte[] hashNum = Hashing.murmur3_128().hashBytes(bytesWord).asBytes();
        long firstHalf = 0;

        for(int index = 0; index < hashNum.length/2; index++){
            //
            firstHalf <<= 8;

            firstHalf |= (hashNum[index] & 0xFF);

        }
        long secondHalf = 0;
        for(int index = hashNum.length/2; index < hashNum.length; index++){
            secondHalf <<= 8;

            secondHalf |= (hashNum[index] & 0xFF);

        }
        for(int index = 0; index < numHashFunctions;index++){
            int bitArrayIndex = Math.floorMod((firstHalf + index * secondHalf),numBits);
            bitArray.set(bitArrayIndex);
        }
    }

    public boolean lookup(String word){
        if((word == null) || word.isEmpty()){
            throw new IllegalArgumentException("word parameter is null or empty");
        }
        byte[] bytesWord = word.getBytes(StandardCharsets.UTF_8);
        byte[] hashNum = Hashing.murmur3_128().hashBytes(bytesWord).asBytes();
        long firstHalf = 0;

        for(int index = 0; index < hashNum.length/2; index++){
            //
            firstHalf <<= 8;

            firstHalf |= (hashNum[index] & 0xFF);

        }
        long secondHalf = 0;
        for(int index = hashNum.length/2; index < hashNum.length; index++){
            secondHalf <<= 8;

            secondHalf |= (hashNum[index] & 0xFF);

        }
        for(int index = 0; index < numHashFunctions;index++){
            int bitArrayIndex = Math.floorMod((firstHalf + index * secondHalf),numBits);

            if(!bitArray.get(bitArrayIndex)){
                return false;
            }

        }
        return true;
    }

}

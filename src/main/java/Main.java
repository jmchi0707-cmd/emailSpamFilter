

/**
 * Replace this entry point with the CLI for the selected CS 2400 project.
 */
public final class Main {
    private Main() {
        // Utility class.
    }

    public static void main(String[] args) {
        BloomFilter testBloomFilter = new BloomFilter(50,.01);
        System.out.println(testBloomFilter.getNumBits());
        System.out.println(testBloomFilter.getNumHashFunctions());
        System.out.println(testBloomFilter.getBitarray().toString   ());
        System.out.println(testBloomFilter.getBitarray().toString());
        System.out.println("Testing if empty bit array falsely detects test");
        System.out.println(testBloomFilter.lookup("test"));
        System.out.println("Adding test");
        testBloomFilter.add("test");
        System.out.println("Testing if lookup on test works after adding it ");
        System.out.println(testBloomFilter.lookup("test"));
        System.out.println("Testing if adding another word breaks anything: currently adding two");
        testBloomFilter.add("two");
        System.out.println("testing it it detects two after being added");
        System.out.println(testBloomFilter.lookup("two"));
        System.out.println("Testing if it detects test after two is added");
        System.out.println(testBloomFilter.lookup("test"));


    }
}

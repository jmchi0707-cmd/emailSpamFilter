# Project report template

Copy this file into your project repository as `docs/PROJECT_REPORT.md` and replace the prompts.

## 1. Project identity
- Project title: Email Spam Filter
- Team members: Jose Chi
- Repository URL: https://github.com/jmchi0707-cmd/emailSpamFilter.git
- Selected difficulty: Medium
- Date: 11-29-2026 

## 2. Problem and users
#### What problem does the application solve? Who uses it? What is explicitly out of scope?


The problem this application solves is filtering spam emails for anyone who uses an email. It uses
fake emails to simulate its filtering effect and shouldn't take real emails.


## 3. Requirements
#### List functional requirements, input constraints, output requirements, and at least three assumptions:

It should be able to intact an email in some sort of format for now I'm using a string. It outputs whether it was
determined to be spam,email, or should be under human review. It assumes you'll provide a string, it also assumes you'll provide the parameters needed 
for the bloom filter to function, and it assumes you'll provide the suspicious words.

## 4. Design
#### Include a small architecture or data-model diagram. Explain the role of every central data structure and the invariant it maintains:
String --> String[] (Through TextProcessor) -->  Two Longs (BloomFilter) --> BitSet(BloomFilter) --> HashSet(Classifier) --> ConfusionMatrix(For stat keeping)


## 5. Core algorithm
#### Provide pseudocode or a step-by-step explanation. Explain why this algorithm is appropriate and identify one alternative you considered:

First thing the code does is accept an email in the form of a String. This String is then turned into a String[] using split(). split() is given the parameter to 
get rid of everything that isn't lowercase letters a-z and before this I forgot to mention it uses .toLowerCase to make the string lowercase. A combination of making everything lowercase and
having split filter out unnecessary characters is that does the normalization. The split is what does the tokenization is whitespace so that does the tokenization for each element in the String[] array.
Before moving on to the bloomFilter the bloomFilter and Classifier should be fed all the suspicious words needed to be counted since we are using a rule-based counting system to determine whether a email is 
suspicious words. The bloomFilter runs a hashFunction called murmurHash3 with 128 bits. so it can be split into two longs evenly into two longs of 64 bits. These two longs are filled through bit packing of 8 bits at a time.
One long being filled by the firstHalf of the 128 hash, second long being filled with secondHalf of the 128 hash. These two are then used in a double hashing function to calculate the 7 bits' indexes to turn on in the bloom filters bit array.
This same double hashing function is used to lookup whether a word is a suspicious word. If all the bits of a token is on in a bitArray then it may be a s suspicious word due to a bloom filter's bit's being able to be turned on by various bits there can be a false positive.
Alternatively I was thinking about using multiple hashFunctions but with using a dynamic number of hashFunctions based on how many expected suspicious words you wanted to use so a dynamic formula like double hashing was a better suit than fixed hash functions.
If it's possibly a suspicious word it escalates to the Classifier which has a HashSet which can guarantee the suspiciousness of a word. If the word is found to be suspicious then classifier increments the count of suspicious words of that email. If the amount of suspicious words falls under the threshold boundary
then it's classified as legitimate, if it's over the boundary, it's spam, inside the boundary, it's under review. The result is then sent to the ConfusionMatrix separately to track it's statistics. The BloomFilter, Classifier, TextProcessor are all wrapped under a class called BloomFilter after realizing it could work better if I made it into one class.  

## 6. Complexity

Let `C` be the number of characters in an email, `T` the number of processed tokens, `L` the number of characters in one token, and `k` the number of Bloom-filter positions checked per token. The email-wide bound uses the configured maximum, though each lookup can stop at the first unset bit.

Tokenization takes `O(C)` time and `O(C)` auxiliary space. A Bloom-filter insertion or lookup takes `O(L + k)` time and `O(L)` temporary space. It encodes and hashes the token once, then derives each bit position from that hash. The exact `HashSet` check takes expected `O(L)` time and `O(1)` auxiliary space for a normalized token. Inserting a normalized word into the set takes expected amortized `O(L)` time. Each word adds one retained entry, and a resize can temporarily allocate space proportional to the number of entries. Choosing the verdict, resetting the counter, updating the confusion matrix, and computing its summary each take `O(1)` time and auxiliary space.

Processing one email takes expected `O(C + Tk)` time and `O(C)` auxiliary space. The processed tokens contain at most a number of characters proportional to `C`, so hashing and exact checks together contribute expected `O(C)` time. With a fixed `k`, the expected time is linear in `C`. The bit array and suspicious-word set are reused across emails. The bit array is allocated and zeroed once according to the configured capacity and target false-positive rate. Loading the fixed vocabulary costs expected time linear in the configuration text length plus up to `k` bit writes per configuration token. The set retains the distinct words and their text.

The [complexity table](COMPLEXITY.md) lists the bounds by operation.

## 7. Testing
#### Summarize normal, boundary, invalid-input, and integration tests. Include the command used to run them and the final result:
85 JUnit tests created my coddex to test for various edgeCases with .txt generated to help test for them like an EmptyEmail.
One catch the JUnit tests helped with was the totalEmails counter for the ConfusionMatrix class. The bug occurred after I was making
the summary function to display all the information I'd want from the ConfusionMatrix I added 3 counters after it's initial creation one 
being totalEmails. I had forgotten to wipe totalEmails when using the wipeCounters() method.

Edge cases testing include but not limited to, empty emails, repeated tokens, unseen tokens, known spam, known non-spam, and deliberately misleading examples.


To run JUnit tests use:
`mvn test`


### Synthetic datasets

3 separate datasets were created as per the requirements for the assignment.

| Path | Contents and use |
| --- | --- |
| `data/train/legitimate/` and `data/train/spam/` | Five messages per label from the original demonstration. Those results informed the threshold, so this split is for development. |
| `data/validation/legitimate/` and `data/validation/spam/` | Five new messages per label for separate development checks. |
| `data/test/legitimate/` and `data/test/spam/` | Five new messages per label held out from threshold tuning. The normal demonstration reports metrics from these two folders only. |
| `data/edge-cases/` | Seven existing cases covering empty input, repeated and unseen tokens, case and punctuation, the review boundary, and misleading messages in both directions. The empty file and the two raw token inputs exercise input handling directly. |
| `data/config/susWordsData.txt` | The suspicious-word list shared by all runs. |

Folder labels describe the intended message. Legitimate mail includes requested or expected correspondence. Spam includes deceptive messages and unsolicited bulk pitches. Suspicious terms can occur in legitimate mail, and deceptive or unsolicited mail can use ordinary vocabulary. Messages are fictional, and all email addresses use `example.com`. The classifier applies fixed rules. The training split is available for manual development.

From the project root, `mvn test` passed all 85 JUnit tests. The final test split yielded three true positives, three true negatives, one false positive, one false negative, and two reviews. Accuracy, precision, and recall were each 0.75 among the eight automatically classified messages.

The edge expectations for empty input, duplicate and unseen tokens, normalization, and the review boundary are checks of the existing validation and classification rules. The two misleading cases have intent-based labels independent of the filter. Their expected filter verdicts describe known errors of the rules.

## 8. Demonstration
#### Link to the demo video. Explain the workflow shown.

https://youtu.be/QT8tJlUilqg

Run `Main.main()` in IntelliJ with the project root as the working directory. From a terminal with the Maven Exec plugin available, use `mvn compile exec:java "-Dexec.mainClass=Main"`. Choose `1` for the final test set, `2` for edge cases, `3` for training/development, or `4` for validation. Each labeled split gets its own confusion matrix. The edge demonstration reports the empty-input rejection and continues through the other cases.

## 9. Limitations and future work
#### Describe known limitations, data-quality concerns, security or privacy concerns, and two realistic extensions:

The synthetic test results describe these fixtures only. They do not establish real-world accuracy. Accuracy, precision, and recall in the summary apply to automatically classified messages, with the review count shown separately.
It's limited by the non-dynamic threshold boundary which makes each threshold not being specified to the email and since there isn't one suspicious word count threshold that's a universal fit some emails are classified ineffectively.

## 10. Contributions and tool disclosure
#### Describe each team member’s contribution. Disclose any generative-AI assistance, external code, datasets, libraries, or tutorials used, including links and what was independently verified:
Presentation slides: https://docs.google.com/presentation/d/1sJcB_bTXpJWpz3s9nbzXCl-8OwbHGeHC/edit?usp=sharing&ouid=113173138547098436858&rtpof=true&sd=true


Generative AI assisted with conceptual explanations and JUnit test generation, synthetic dataset creation, drafting documentation for synthetic datsets. I reviewed the generated tests and independently verified their expected results. Production code was written independently.

Codex assisted with complexity analysis and drafting COMPLEXITY.md. I reviewed the bounds against the implementation and revised the explanations. Additionally I compared it to previously calculated time and space complexity from the presentation.
For the dataset reorganization, Codex generated the 20 fictional validation and test emails and assigned their labels from message intent before evaluation. Codex also added header/body separators to the original formatted messages and replaced real-world references in the original training emails where needed. The seven original edge cases were retained.

Bloom Filters Explanation:
https://www.youtube.com/watch?v=V3pzxngeLqw

Bloom Filters Size:
https://stackoverflow.com/questions/658439/how-many-hash-functions-does-my-bloom-filter-need

Bitset to use for BitArray in bloom filter:
https://docs.oracle.com/javase/8/docs/api/java/util/BitSet.html

Google Guava: Found out I needed a seeded hashing function so need a library
https://guava.dev

Google Guava murmurHash:
https://guava.dev/releases/19.0/api/docs/com/google/common/hash/Hashing.html

Learning Google Guava hashing:
https://mojoauth.com/security-guides/murmurhash-in-java

ByteBuffer because apparently you can't just append longs together:
https://docs.oracle.com/javase/8/docs/api/java/nio/ByteBuffer.html

Decided to learn byte handling instead:
https://www.youtube.com/watch?v=F6evDv3SCUw


https://docs.oracle.com/javase/tutorial/java/nutsandbolts/opsummary.html

Learning Path class in java (Praying it's similar to python):
https://www.geeksforgeeks.org/java/java-nio-file-paths-class-in-java/

Learning more path:
https://codesignal.com/learn/courses/fundamentals-of-text-data-manipulation-in-java-1/lessons/fundamentals-of-text-data-manipulation-in-java-reading-text-files

Tutorial for path walking:
https://www.youtube.com/watch?v=D4WsXWPPnuo&t=123s

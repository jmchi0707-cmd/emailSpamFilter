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
fake emails to simulate it's filtering effect and shouldn't take real emails


## 3. Requirements
#### List functional requirements, input constraints, output requirements, and at least three assumptions:
## 4. Design
#### Include a small architecture or data-model diagram. Explain the role of every central data structure and the invariant it maintains:
## 5. Core algorithm
#### Provide pseudocode or a step-by-step explanation. Explain why this algorithm is appropriate and identify one alternative you considered:
## 6. Complexity
#### Define the input-size variables. Give time and auxiliary-space complexity for every required operation. If you benchmarked, include the fixture sizes, environment, measurement method, and results:
## 7. Testing
#### Summarize normal, boundary, invalid-input, and integration tests. Include the command used to run them and the final result:

## 8. Demonstration
#### Link to the demo video. Explain the workflow shown.

## 9. Limitations and future work
#### Describe known limitations, data-quality concerns, security or privacy concerns, and two realistic extensions:

## 10. Contributions and tool disclosure
#### Describe each team member’s contribution. Disclose any generative-AI assistance, external code, datasets, libraries, or tutorials used, including links and what was independently verified:

Generative AI assisted with conceptual explanations and JUnit test generation. I reviewed the generated tests and independently verified their expected results. Production code was written independently.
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
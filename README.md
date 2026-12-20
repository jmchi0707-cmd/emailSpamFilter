# Email Spam Filter

An offline, rule-based email spam classifier written in Java for CS 2400 (Data Structures and Advanced Programming) at Cal Poly Pomona. The project explores how probabilistic data structures, exact membership checks, and classification metrics can be combined in an email filtering pipeline.

## Project demonstration

[Watch the demo video](https://youtu.be/QT8tJlUilqg) | [View the project presentation](https://docs.google.com/presentation/d/1sJcB_bTXpJWpz3s9nbzXCl-8OwbHGeHC/edit?usp=sharing)

## Features

- Custom Bloom filter backed by Java's `BitSet`, with configurable expected capacity and target false-positive probability.
- Guava's 128-bit MurmurHash3 and double hashing to derive Bloom filter bit positions.
- Exact suspicious-word verification with a `HashSet` to prevent Bloom filter membership false positives from inflating the word count.
- Text normalization and tokenization, with configurable classification thresholds for legitimate, review, and spam decisions.
- Confusion matrix reporting, including accuracy, precision, recall, and messages flagged for review.
- Separate synthetic development, validation, test, and edge-case datasets.
- 85 JUnit tests covering the data structures, text processing, classification, and evaluation logic.

## How it works

```text
Email text
    |
    v
Normalize and tokenize
    |
    v
Bloom filter membership check
    |
    v (possible match)
Exact HashSet verification
    |
    v
Count verified suspicious-word occurrences
    |
    v
Legitimate / Review / Spam
    |
    v
Confusion matrix and evaluation metrics
```

The Bloom filter checks whether a token might belong to the suspicious-word vocabulary. Possible matches are verified against the exact vocabulary before being counted. The classifier then compares the total against its configured threshold and review boundary.

## Getting started

### Requirements

- JDK 17 or newer
- Apache Maven
- Internet access for Maven's initial dependency downloads

### Build and run

```bash
git clone https://github.com/jmchi0707-cmd/emailSpamFilter.git
cd emailSpamFilter
mvn compile exec:java "-Dexec.mainClass=Main"
```

Run these commands from the repository root. Alternatively, open the Maven project in IntelliJ IDEA and run `Main.java` with the repository root as its working directory.

Select an option when prompted:

| Option | Dataset |
| --- | --- |
| 1 | Final test |
| 2 | Edge cases |
| 3 | Training/development |
| 4 | Validation |

The labeled datasets produce a confusion matrix summary. The edge-case mode demonstrates unusual inputs and empty-email rejection.

## Testing and evaluation

Run the automated test suite from the repository root:

```bash
mvn clean test
```

The recorded project test run passed all 85 JUnit tests.

The final synthetic test dataset contains 10 messages: five labeled spam and five labeled legitimate. The project report records the following results:

| Result | Value |
| --- | ---: |
| True positives | 3 |
| True negatives | 3 |
| False positives | 1 |
| False negatives | 1 |
| Flagged for review | 2 |
| Automatically classified | 8/10 |
| Accuracy (automatically classified) | 75% |
| Precision (automatically classified) | 75% |
| Recall (automatically classified) | 75% |

These metrics exclude the two review decisions. They describe a small, fictional test dataset, not expected real-world performance.

## Repository structure

```text
emailSpamFilter/
├── data/
│   ├── config/             # Suspicious-word vocabulary
│   ├── train/              # Development fixtures
│   ├── validation/         # Validation fixtures
│   ├── test/               # Held-out test fixtures
│   └── edge-cases/         # Unusual and invalid inputs
├── docs/                   # Technical documentation
├── src/
│   ├── main/java/          # Implementation
│   └── test/java/          # JUnit tests
└── pom.xml                 # Maven configuration
```

## Technical documentation

- [Design and architecture](docs/DESIGN.md)
- [Time and space complexity analysis](docs/COMPLEXITY.md)
- [Project report, references, and tool disclosure](docs/PROJECT_REPORT.md)

## Limitations

- The system is rule-based, not a trained machine learning model.
- Fixed thresholds and a manually selected vocabulary can misclassify messages; repeated words can affect the score.
- The synthetic datasets are small and do not establish real-world accuracy.
- This educational application reads local text files. It does not connect to email accounts, automatically block messages, or delete mail.

## Author and tool disclosure

**Jose Chi** — Java implementation, data structure design, classification logic, and project evaluation.

Generative AI was used for conceptual explanations, JUnit test generation, synthetic fixtures, and documentation assistance. Production code was written independently; generated tests and complexity analysis were reviewed by the author. See the [project report](docs/PROJECT_REPORT.md) for the full disclosure and external references.

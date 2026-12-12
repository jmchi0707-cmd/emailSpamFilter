# Design

This project is an offline, rule-based email spam Filter. It processes synthetic emails stored on file into one of three results. These results are either spam,legitimate, or review.

## Main components

- Main handles file handling, predictions and actual labels and confusionMatrix
- TextProcessor is responsible for normalizing and tokenizing Strings which are meant to represent emails.
- BloomFilter is responsible for storing and checking membership for suspicious words. It escalates to the Classifier if a word could possibly be a suspicious word.
- Classifier stores exact suspicious word vocabulary in a HashSet and matching count token occurances
- EmailSpamFilter connects the previous three classes together
- ConfusionMatrix records predictions and reports metrics

## Processing Sequences

1. Load the suspicious-word configuration into the classifier
   and Bloom filter.
2. Read an email from a local fixture.
3. Normalize and tokenize its text.
4. Check each token against the Bloom filter.
5. If the Bloom filter reports possible membership, verify the
   token against the classifier's HashSet.
6. Count verified suspicious-word occurrences.
7. Produce a legitimate, review, or spam result.
8. Compare that prediction with the fixture's actual label.


## BitSet

The Bloom filter uses the built in java BitSet to represent bits. This provides compact bit storage

Bloom lookups can produce falsePositives so if something is potentially positive we escalate to the Classifer to confirm membership within the suspicious word list.

### HashSet <String>
This classifier uses a HashSet string to store the exact suspicious word membership. HashSets are used due to their fast lookup and insertion
and that they naturally reject duplicates which the bloom filter also deals with. In this implementation for a small dataset the positives for a hashSet and bloom filter are small or negative
but when using for a large dataset the results become clearly positive when it comes to time and space complexity.

### Token array and ArrayList

TextProcessor temporarily hold non-empty tokens in an ArrayList which is then turned into an String array.

Repeated tokens are kept since classifier counts occurrences of suspicious words.


### Hashing design


Guava's MurmurHash3 produces a deterministic 128-bit hash.  The implementation packs its two eight-byte halves into
two long values.

Double hashing derives the Bloom positions from these values.  Insertion and lookup use the same calculation and parameters.

The Bloom size and hash count are calculated from the expected number of items and the target false-positive probability. The target probability is an estimate, not a measured guarantee. 
The formula for the size and hash count's formula is derived from a Stack overflow forum i found in the contributions section.

## Classification decisions

The threshold for amount of suspicious words is manually selected and the threshold boundary is 10% above and below the selected number.

Scores inside the threshold are review
Scores underneath threshold are legitimate
Scores above the threshold are spam

## Dataset separation

- Training/development fixtures support manual rule development.
- Validation fixtures support threshold selection.
- Test fixtures evaluate the frozen configuration.
- Edge-case fixtures demonstrate unusual or invalid inputs.

Normal evaluation and edge-case demonstrations are kept separate. The suspicious-word file is configuration rather than a test email.

## Evaluation

The confusion matrix records true positives, true negatives, false positives, false negatives, and review decisions.

Accuracy, precision, and recall are calculated only for automatically classified messages. Review decisions are reported
separately, so these metrics do not describe every input email.

## Limitations and safety

The vocab is manually selected and synthetic datasets is small, results don't establish real-world accuracy.

Legitimate messages can contain suspicious words, and spam can avoid them. Repetition can also inflate a message's score.

The current file-processing approach tokenizes the complete email text, including header text.

This is an educational offline demonstration. It does not connect to real mailboxes, delete messages, or automatically block mail. Fixtures use fictional content and example.com addresses.
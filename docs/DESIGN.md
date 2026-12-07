# Design

## Classes

### TextProcessor
I've decided to use a singular class to handle normalization of text and it's Tokenization

## Data Structures

### Bloom Filter:
A bloom filter is used to determine whether words from the email are in a suspicious word collection


Questions for myself:
How would I store suspicious words efficiently in the bloom filter?:
I'll just preload the suspicious words into the bloom filter
How would I go about storing the suspicious words in the class?:
I'll use a hashset

Determining size of bloom filter:

### Classifier

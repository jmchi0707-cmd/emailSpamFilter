# Time and space complexity

- `C` = email characters, including headers and body
- `T` = processed tokens
- `L` = characters in one token
- `k` = Bloom-filter positions checked per token. Email-wide bounds use the configured maximum.

| Operation | Time | Auxiliary space | What determines the cost |
| --- | --- | --- | --- |
| Tokenize one email | `O(C)` | `O(C)` | Lowercase the input, split it into runs of letters, and collect the nonempty tokens. The token text and references fit within `O(C)`. |
| Insert one token into the Bloom filter | `O(L + k)` | `O(L)` | Encode and hash the token once, then derive and set all `k` bit positions. The UTF-8 byte array is temporary. |
| Look up one token in the Bloom filter | `O(L + k)` | `O(L)` | Encode and hash the token once, then check the derived positions. A lookup can stop at the first unset bit. |
| Insert one configured token into the classifier's `HashSet` | Expected amortized `O(L)` | `O(1)` for normalized input between resizes | Normalization and hashing can scan the token. The set keeps one entry per distinct word, and occasional resizing takes temporary space proportional to the number of entries. |
| Confirm one Bloom-filter match in the `HashSet` | Expected `O(L)` | `O(1)` for normalized input | The lookup can scan the token to check case and compare strings. A confirmed match increments the counter. |
| Choose a verdict and reset the counter | `O(1)` | `O(1)` | Compare one counter with the review boundaries and reset it. |
| Classify one email with the configured filter | Expected `O(C + Tk)` | `O(C)` | The total length of all processed tokens is `O(C)`. The Bloom filter adds at most `k` bit checks per token, and the temporary buffers are used one token at a time. |
| Update the confusion matrix or compute its summary | `O(1)` | `O(1)` | Evaluation uses two fixed labels and a fixed number of counters and metrics. |

Auxiliary space is temporary working memory. The filter also retains a bit array whose size depends on the configured capacity and target false-positive rate, and a `HashSet` that stores the distinct suspicious words. The array is allocated and zeroed once. Loading the word list takes expected time linear in the configuration text length plus up to `k` bit writes per configuration token. The filter uses a fixed word list and threshold.

The demo reads and prints one email at a time, which adds work linear in the message length. The demo also sorts and holds the file paths for each folder before processing its emails.

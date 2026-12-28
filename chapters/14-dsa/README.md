# Chapter 14 — Java Data Structures & Algorithms (120 Curated Problems)

**Q279–Q398 · 15 algorithm families · Java 17 · 120 problem-specific JUnit tests**

[Handbook home](../../README.md) · [Complete 398-question index](../../QUESTIONS.md) · [Runnable Java/Maven DSA lab](../../examples/ch14-dsa/README.md) · [Study roadmap](../../ROADMAP.md)

## How to use this chapter

For each question, **first explain the brute-force baseline**, then derive the optimized algorithm, write the code without looking, dry-run edge cases and state time/space complexity. The topic page includes a runnable Java method, algorithm explanation, example run, baseline alternative and interview follow-up. A matching JUnit method covers the main sample (120 methods total); tests are **not exhaustive proofs**, and additional randomized/property tests are recommended.

The examples are organized as one cohesive Java class and one JUnit class per topic; they are not split into 120 Maven modules. A baseline is usually described rather than implemented because 120 duplicate slow implementations would make the study resource less maintainable; where a substantially different implementation is instructive, derive and add it as an exercise.

## Topic directory

| # | Topic | Questions | Java source | Tests |
|---|---|---|---|---|
| 01 | [Arrays](01-arrays.md) | Q279–Q286 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/arrays/ArraysProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/arrays/ArraysProblemsTest.java) |
| 02 | [Strings](02-strings.md) | Q287–Q294 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/strings/StringsProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/strings/StringsProblemsTest.java) |
| 03 | [Hashing](03-hashing.md) | Q295–Q302 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/hashing/HashingProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/hashing/HashingProblemsTest.java) |
| 04 | [Sliding Window](04-sliding-window.md) | Q303–Q310 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/slidingwindow/SlidingWindowProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/slidingwindow/SlidingWindowProblemsTest.java) |
| 05 | [Two Pointers](05-two-pointers.md) | Q311–Q318 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/twopointers/TwoPointersProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/twopointers/TwoPointersProblemsTest.java) |
| 06 | [Binary Search](06-binary-search.md) | Q319–Q326 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/binarysearch/BinarySearchProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/binarysearch/BinarySearchProblemsTest.java) |
| 07 | [Stacks and Queues](07-stacks-queues.md) | Q327–Q334 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/stacksqueues/StacksQueuesProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/stacksqueues/StacksQueuesProblemsTest.java) |
| 08 | [Linked Lists](08-linked-lists.md) | Q335–Q342 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/linkedlists/LinkedListsProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/linkedlists/LinkedListsProblemsTest.java) |
| 09 | [Binary Trees and BST](09-trees.md) | Q343–Q350 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/trees/TreesProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/trees/TreesProblemsTest.java) |
| 10 | [Heaps and Priority Queues](10-heaps.md) | Q351–Q358 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/heaps/HeapsProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/heaps/HeapsProblemsTest.java) |
| 11 | [Tries and Prefix Search](11-tries.md) | Q359–Q366 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/tries/TriesProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/tries/TriesProblemsTest.java) |
| 12 | [Graphs, BFS/DFS, Dijkstra, DSU](12-graphs.md) | Q367–Q374 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/graphs/GraphsProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/graphs/GraphsProblemsTest.java) |
| 13 | [Dynamic Programming](13-dynamic-programming.md) | Q375–Q382 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/dp/DynamicProgrammingProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/dp/DynamicProgrammingProblemsTest.java) |
| 14 | [Greedy, Intervals, Backtracking](14-greedy-backtracking.md) | Q383–Q390 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/greedybacktracking/GreedyBacktrackingProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/greedybacktracking/GreedyBacktrackingProblemsTest.java) |
| 15 | [Bit Manipulation](15-bit-manipulation.md) | Q391–Q398 | [Solution class](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/bitmanipulation/BitManipulationProblems.java) | [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/bitmanipulation/BitManipulationProblemsTest.java) |

## Complete list of 120 curated problems

### 01. [Arrays](01-arrays.md)

- **Q279.** Maximum subarray sum — [explanation, code and dry run](01-arrays.md)
- **Q280.** Product except self — [explanation, code and dry run](01-arrays.md)
- **Q281.** Rotate array right — [explanation, code and dry run](01-arrays.md)
- **Q282.** Merge sorted arrays — [explanation, code and dry run](01-arrays.md)
- **Q283.** Find missing number — [explanation, code and dry run](01-arrays.md)
- **Q284.** Move zeros to end — [explanation, code and dry run](01-arrays.md)
- **Q285.** First duplicate value — [explanation, code and dry run](01-arrays.md)
- **Q286.** Majority element — [explanation, code and dry run](01-arrays.md)

### 02. [Strings](02-strings.md)

- **Q287.** Reverse string by code points — [explanation, code and dry run](02-strings.md)
- **Q288.** Valid palindrome ignoring punctuation — [explanation, code and dry run](02-strings.md)
- **Q289.** Longest common prefix — [explanation, code and dry run](02-strings.md)
- **Q290.** String compression — [explanation, code and dry run](02-strings.md)
- **Q291.** Longest substring without repeating characters — [explanation, code and dry run](02-strings.md)
- **Q292.** Remove adjacent duplicates — [explanation, code and dry run](02-strings.md)
- **Q293.** Parse integer with overflow detection — [explanation, code and dry run](02-strings.md)
- **Q294.** Check rotation — [explanation, code and dry run](02-strings.md)

### 03. [Hashing](03-hashing.md)

- **Q295.** Two sum indices — [explanation, code and dry run](03-hashing.md)
- **Q296.** Valid anagram — [explanation, code and dry run](03-hashing.md)
- **Q297.** Group anagrams — [explanation, code and dry run](03-hashing.md)
- **Q298.** Longest consecutive sequence — [explanation, code and dry run](03-hashing.md)
- **Q299.** Subarray sum equals K — [explanation, code and dry run](03-hashing.md)
- **Q300.** First unique character index — [explanation, code and dry run](03-hashing.md)
- **Q301.** Contains duplicate within K — [explanation, code and dry run](03-hashing.md)
- **Q302.** Set intersection sorted — [explanation, code and dry run](03-hashing.md)

### 04. [Sliding Window](04-sliding-window.md)

- **Q303.** Maximum sum fixed window — [explanation, code and dry run](04-sliding-window.md)
- **Q304.** Minimum length sum at least target — [explanation, code and dry run](04-sliding-window.md)
- **Q305.** Longest at most K distinct — [explanation, code and dry run](04-sliding-window.md)
- **Q306.** Minimum window containing characters — [explanation, code and dry run](04-sliding-window.md)
- **Q307.** Longest ones after K flips — [explanation, code and dry run](04-sliding-window.md)
- **Q308.** Find anagram start indices — [explanation, code and dry run](04-sliding-window.md)
- **Q309.** Maximum consecutive fruits — [explanation, code and dry run](04-sliding-window.md)
- **Q310.** Longest repeating char replacement — [explanation, code and dry run](04-sliding-window.md)

### 05. [Two Pointers](05-two-pointers.md)

- **Q311.** Sorted two sum — [explanation, code and dry run](05-two-pointers.md)
- **Q312.** Three sum unique triplets — [explanation, code and dry run](05-two-pointers.md)
- **Q313.** Container with most water — [explanation, code and dry run](05-two-pointers.md)
- **Q314.** Remove duplicates sorted array — [explanation, code and dry run](05-two-pointers.md)
- **Q315.** Sort colors — [explanation, code and dry run](05-two-pointers.md)
- **Q316.** Trapping rain water — [explanation, code and dry run](05-two-pointers.md)
- **Q317.** Valid palindrome after one deletion — [explanation, code and dry run](05-two-pointers.md)
- **Q318.** Squares of sorted array — [explanation, code and dry run](05-two-pointers.md)

### 06. [Binary Search](06-binary-search.md)

- **Q319.** Classic binary search — [explanation, code and dry run](06-binary-search.md)
- **Q320.** Lower bound — [explanation, code and dry run](06-binary-search.md)
- **Q321.** First and last occurrence — [explanation, code and dry run](06-binary-search.md)
- **Q322.** Search rotated sorted array — [explanation, code and dry run](06-binary-search.md)
- **Q323.** Minimum rotated array — [explanation, code and dry run](06-binary-search.md)
- **Q324.** Integer square root — [explanation, code and dry run](06-binary-search.md)
- **Q325.** Peak element index — [explanation, code and dry run](06-binary-search.md)
- **Q326.** Ship packages within D days — [explanation, code and dry run](06-binary-search.md)

### 07. [Stacks and Queues](07-stacks-queues.md)

- **Q327.** Valid parentheses — [explanation, code and dry run](07-stacks-queues.md)
- **Q328.** Next greater element to right — [explanation, code and dry run](07-stacks-queues.md)
- **Q329.** Daily temperatures — [explanation, code and dry run](07-stacks-queues.md)
- **Q330.** Evaluate reverse Polish notation — [explanation, code and dry run](07-stacks-queues.md)
- **Q331.** Largest rectangle histogram — [explanation, code and dry run](07-stacks-queues.md)
- **Q332.** Min stack — [explanation, code and dry run](07-stacks-queues.md)
- **Q333.** Queue using two stacks — [explanation, code and dry run](07-stacks-queues.md)
- **Q334.** Sliding window maximum — [explanation, code and dry run](07-stacks-queues.md)

### 08. [Linked Lists](08-linked-lists.md)

- **Q335.** Reverse singly linked list — [explanation, code and dry run](08-linked-lists.md)
- **Q336.** Detect cycle Floyd — [explanation, code and dry run](08-linked-lists.md)
- **Q337.** Middle node — [explanation, code and dry run](08-linked-lists.md)
- **Q338.** Merge two sorted lists — [explanation, code and dry run](08-linked-lists.md)
- **Q339.** Remove nth node from end — [explanation, code and dry run](08-linked-lists.md)
- **Q340.** Palindrome linked list — [explanation, code and dry run](08-linked-lists.md)
- **Q341.** Intersection of linked lists — [explanation, code and dry run](08-linked-lists.md)
- **Q342.** Add two numbers reversed digits — [explanation, code and dry run](08-linked-lists.md)

### 09. [Binary Trees and BST](09-trees.md)

- **Q343.** Binary tree maximum depth — [explanation, code and dry run](09-trees.md)
- **Q344.** Inorder traversal iterative — [explanation, code and dry run](09-trees.md)
- **Q345.** Binary tree level order — [explanation, code and dry run](09-trees.md)
- **Q346.** Validate BST range — [explanation, code and dry run](09-trees.md)
- **Q347.** Lowest common ancestor BST — [explanation, code and dry run](09-trees.md)
- **Q348.** Diameter of binary tree — [explanation, code and dry run](09-trees.md)
- **Q349.** Invert binary tree — [explanation, code and dry run](09-trees.md)
- **Q350.** Path sum root-to-leaf — [explanation, code and dry run](09-trees.md)

### 10. [Heaps and Priority Queues](10-heaps.md)

- **Q351.** Kth largest element — [explanation, code and dry run](10-heaps.md)
- **Q352.** Top K frequent numbers — [explanation, code and dry run](10-heaps.md)
- **Q353.** Merge K sorted arrays — [explanation, code and dry run](10-heaps.md)
- **Q354.** Median from data stream — [explanation, code and dry run](10-heaps.md)
- **Q355.** K closest points to origin — [explanation, code and dry run](10-heaps.md)
- **Q356.** Connect ropes minimum cost — [explanation, code and dry run](10-heaps.md)
- **Q357.** Last stone weight — [explanation, code and dry run](10-heaps.md)
- **Q358.** Smallest range across K lists — [explanation, code and dry run](10-heaps.md)

### 11. [Tries and Prefix Search](11-tries.md)

- **Q359.** Insert and search word — [explanation, code and dry run](11-tries.md)
- **Q360.** Longest common prefix via trie — [explanation, code and dry run](11-tries.md)
- **Q361.** Wildcard dictionary dot matches one — [explanation, code and dry run](11-tries.md)
- **Q362.** Find words on board — [explanation, code and dry run](11-tries.md)
- **Q363.** Replace words by shortest root — [explanation, code and dry run](11-tries.md)
- **Q364.** Autocomplete prefix suggestions — [explanation, code and dry run](11-tries.md)
- **Q365.** Count distinct substrings — [explanation, code and dry run](11-tries.md)
- **Q366.** Longest word with all prefixes — [explanation, code and dry run](11-tries.md)

### 12. [Graphs, BFS/DFS, Dijkstra, DSU](12-graphs.md)

- **Q367.** BFS shortest path unweighted — [explanation, code and dry run](12-graphs.md)
- **Q368.** DFS count components — [explanation, code and dry run](12-graphs.md)
- **Q369.** Course schedule topological order possible — [explanation, code and dry run](12-graphs.md)
- **Q370.** Bipartite graph — [explanation, code and dry run](12-graphs.md)
- **Q371.** Dijkstra shortest distance — [explanation, code and dry run](12-graphs.md)
- **Q372.** Union-find cycle undirected — [explanation, code and dry run](12-graphs.md)
- **Q373.** Number of islands — [explanation, code and dry run](12-graphs.md)
- **Q374.** Flood fill — [explanation, code and dry run](12-graphs.md)

### 13. [Dynamic Programming](13-dynamic-programming.md)

- **Q375.** Climbing stairs — [explanation, code and dry run](13-dynamic-programming.md)
- **Q376.** House robber — [explanation, code and dry run](13-dynamic-programming.md)
- **Q377.** Coin change min coins — [explanation, code and dry run](13-dynamic-programming.md)
- **Q378.** Longest increasing subsequence — [explanation, code and dry run](13-dynamic-programming.md)
- **Q379.** Longest common subsequence — [explanation, code and dry run](13-dynamic-programming.md)
- **Q380.** Unique paths grid — [explanation, code and dry run](13-dynamic-programming.md)
- **Q381.** 0/1 knapsack value — [explanation, code and dry run](13-dynamic-programming.md)
- **Q382.** Edit distance — [explanation, code and dry run](13-dynamic-programming.md)

### 14. [Greedy, Intervals, Backtracking](14-greedy-backtracking.md)

- **Q383.** Jump game reachability — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q384.** Minimum jumps — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q385.** Non-overlapping intervals deletions — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q386.** Merge overlapping intervals — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q387.** Subsets power set — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q388.** Generate balanced parentheses — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q389.** Permutations of distinct values — [explanation, code and dry run](14-greedy-backtracking.md)
- **Q390.** Combination sum reusable choices — [explanation, code and dry run](14-greedy-backtracking.md)

### 15. [Bit Manipulation](15-bit-manipulation.md)

- **Q391.** Single number among pairs — [explanation, code and dry run](15-bit-manipulation.md)
- **Q392.** Count set bits — [explanation, code and dry run](15-bit-manipulation.md)
- **Q393.** Is power of two — [explanation, code and dry run](15-bit-manipulation.md)
- **Q394.** Missing number via XOR — [explanation, code and dry run](15-bit-manipulation.md)
- **Q395.** Reverse 32 bits — [explanation, code and dry run](15-bit-manipulation.md)
- **Q396.** Hamming distance — [explanation, code and dry run](15-bit-manipulation.md)
- **Q397.** Subset masks — [explanation, code and dry run](15-bit-manipulation.md)
- **Q398.** Sum without plus — [explanation, code and dry run](15-bit-manipulation.md)

## Interview practice cadence

- **Weeks 1–2:** Arrays, Strings, Hashing, Sliding Window, Two Pointers and Binary Search; solve from scratch before reading solutions.
- **Weeks 3–4:** Stacks/Queues, Linked Lists, Trees and Heaps; practice pointer/stack diagrams on paper.
- **Weeks 5–6:** Tries, Graphs (BFS/DFS/topological sort/Dijkstra/DSU), Dynamic Programming.
- **Weeks 7–8:** Greedy/Backtracking and Bit Manipulation, then mixed timed sets, randomized test cases and mock interviews.

**Timed rubric:** clarify the problem and constraints (2 min), brute force (3 min), optimized invariant (3 min), implement (15 min), test edge cases (5 min), defend complexity (2 min). A correct answer means you can reproduce the code and reasoning, not just read it.

## Accuracy and production boundaries

This is a **Java DSA interview training lab**, not a production backend library. Some algorithms assume sorted data, positive-only inputs, unique graph values, binary input or bounded integer arithmetic; each chapter describes its assumptions. Node/cell references in demonstrations are local and mutable. Do not use the linked implementations to claim transactional consistency, secure API behavior, or distributed guarantees. Java 17 compatibility and JUnit test results are determined by the latest GitHub Actions run, not by publishing source files.

```bash
mvn -B -ntp -f examples/ch14-dsa/pom.xml verify
```

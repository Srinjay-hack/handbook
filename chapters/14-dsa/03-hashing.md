# Hashing — Java DSA Patterns

[Chapter 14 overview](README.md) · [Java implementation](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/hashing/HashingProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/hashing/HashingProblemsTest.java)

**Eight runnable Java 17 solutions.** Read each explanation, hand-trace the example, then implement from memory. Complexity assumes standard RAM model and excludes output unless specified. Tests validate listed cases only; add adversarial cases.

## Q295. Two sum indices

**Problem and contract.** Implement **Two sum indices** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Nested search over pairs O(n²).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static int[] twoSum(int[] a,int target) {
    Map<Integer,Integer> seen=new HashMap<>();
    for(int i=0;i<a.length;i++) {
        Integer j=seen.get(target-a[i]);
        if(j!=null)return new int[] {
            j,i
        };
        seen.putIfAbsent(a[i],i);
    }
    return new int[0];
}
```

**Why it works:** 2 at index 0 stored; at 7 search target−7=2 → [0,1]. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** 2 at index 0 stored; at 7 search target−7=2 → [0,1].

**Time and space:** Expected O(n) time, O(n) map memory.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(twoSum(new int[]{2,7,11,15},9),new int[]{0,1}));` from the linked test class.

**Interview follow-up:** How does integer overflow in target-a[i] affect correctness?

---

## Q296. Valid anagram

**Problem and contract.** Implement **Valid anagram** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Sort code points and compare O(n log n).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static boolean anagram(String a,String b) {
    int[] x=a.codePoints().toArray(),y=b.codePoints().toArray();
    if(x.length!=y.length)return false;
    Map<Integer,Integer> m=new HashMap<>();
    for(int c:x)m.merge(c,1,Integer::sum);
    for(int c:y) {
        Integer n=m.get(c);
        if(n==null)return false;
        if(n==1)m.remove(c);
        else m.put(c,n-1);
    }
    return m.isEmpty();
}
```

**Why it works:** listen and silent share exactly the same code point frequencies. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** listen and silent share exactly the same code point frequencies.

**Time and space:** Expected O(n) time, O(k) unique code point memory.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(anagram("listen","silent") && !anagram("rat","car"));` from the linked test class.

**Interview follow-up:** How to normalize accents and case without changing intended semantics?

---

## Q297. Group anagrams

**Problem and contract.** Implement **Group anagrams** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Compare each new word against all existing groups O(m²k log k).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static List<List<String>> groupAnagrams(String[] words) {
    Map<String,List<String>> map=new LinkedHashMap<>();
    for(String w:words) {
        int[] cp=w.codePoints().sorted().toArray();
        String key=Arrays.toString(cp);
        map.computeIfAbsent(key,z->new ArrayList<>()).add(w);
    }
    return new ArrayList<>(map.values());
}
```

**Why it works:** eat/tea/ate → sorted [a,e,t] ⇒ same bucket; tan separate. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** eat/tea/ate → sorted [a,e,t] ⇒ same bucket; tan separate.

**Time and space:** O(m*k log k) time, O(m*k) storage, k max code points.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(groupAnagrams(new String[]{"eat","tea","tan","ate"}).stream().anyMatch(x->x.size()==3&&x.contains("ate")));` from the linked test class.

**Interview follow-up:** Could a fixed 26-count vector improve ASCII lowercase performance?

---

## Q298. Longest consecutive sequence

**Problem and contract.** Implement **Longest consecutive sequence** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Sort and scan O(n log n).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static int longestConsecutive(int[] a) {
    Set<Integer> set=new HashSet<>();
    for(int n:a)set.add(n);
    int best=0;
    for(int x:set) {
        if(x!=Integer.MIN_VALUE&&set.contains(x-1))continue;
        int n=x,len=1;
        while(n<Integer.MAX_VALUE&&set.contains(n+1)) {
            n++;
            len++;
        }
        best=Math.max(best,len);
    }
    return best;
}
```

**Why it works:** 1,2,3,4 form a run length 4 despite shuffled input. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** 1,2,3,4 form a run length 4 despite shuffled input.

**Time and space:** Expected O(n) time, O(n) space; overflow boundaries guarded.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(longestConsecutive(new int[]{100,4,200,1,3,2})==4);` from the linked test class.

**Interview follow-up:** Why is checking only sequence starts essential for O(n)?

---

## Q299. Subarray sum equals K

**Problem and contract.** Implement **Subarray sum equals K** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Enumerate all intervals and accumulate O(n²).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static long countSumK(int[] a,int k) {
    Map<Long,Long> freq=new HashMap<>();
    freq.put(0L,1L);
    long prefix=0,ans=0;
    for(int x:a) {
        prefix+=x;
        ans+=freq.getOrDefault(prefix-k,0L);
        freq.merge(prefix,1L,Long::sum);
    }
    return ans;
}
```

**Why it works:** 1,1,1 with k=2: prefix 2 sees earlier 0; prefix 3 sees earlier 1 → 2. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** 1,1,1 with k=2: prefix 2 sees earlier 0; prefix 3 sees earlier 1 → 2.

**Time and space:** Expected O(n) time, O(n) prefix map.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(countSumK(new int[]{1,1,1},2)==2 && countSumK(new int[]{0,0},0)==3);` from the linked test class.

**Interview follow-up:** Why does a sliding window fail with negative values?

---

## Q300. First unique character index

**Problem and contract.** Implement **First unique character index** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** For each character count occurrences in the full string O(n²).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static int firstUniqueIndex(String s) {
    int[] a=s.codePoints().toArray();
    Map<Integer,Integer> count=new HashMap<>();
    for(int c:a)count.merge(c,1,Integer::sum);
    for(int i=0;i<a.length;i++)if(count.get(a[i])==1)return i;
    return -1;
}
```

**Why it works:** leetcode: l occurs once; first code point index is 0. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** leetcode: l occurs once; first code point index is 0.

**Time and space:** O(n) expected time and O(k) space; index is by code point.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(firstUniqueIndex("leetcode")==0 && firstUniqueIndex("aabb")==-1);` from the linked test class.

**Interview follow-up:** How do you return the UTF-16 index for Java substring operations?

---

## Q301. Contains duplicate within K

**Problem and contract.** Implement **Contains duplicate within K** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Nested index-pair search O(n²).

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static boolean nearbyDuplicate(int[] a,int k) {
    if(k<0)return false;
    Map<Integer,Integer> last=new HashMap<>();
    for(int i=0;i<a.length;i++) {
        Integer old=last.put(a[i],i);
        if(old!=null&&i-old<=k)return true;
    }
    return false;
}
```

**Why it works:** 1 at indices 0 and 3 → distance 3, so true for k=3. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** 1 at indices 0 and 3 → distance 3, so true for k=3.

**Time and space:** Expected O(n) time, O(n) space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(nearbyDuplicate(new int[]{1,2,3,1},3) && !nearbyDuplicate(new int[]{1,2,3,1},2));` from the linked test class.

**Interview follow-up:** How to reduce storage using a sliding HashSet of size k?

---

## Q302. Set intersection sorted

**Problem and contract.** Implement **Set intersection sorted** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Nested membership O(nm), then sort duplicates.

**Optimized solution (compilable method from the linked HashingProblems.java):**

```java
public static int[] intersection(int[] a,int[] b) {
    Set<Integer> left=new HashSet<>(),matches=new TreeSet<>();
    for(int x:a)left.add(x);
    for(int y:b)if(left.contains(y))matches.add(y);
    return matches.stream().mapToInt(Integer::intValue).toArray();
}
```

**Why it works:** Duplicates collapse, and intersecting 2 and 4 return sorted [2,4]. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** Duplicates collapse, and intersecting 2 and 4 return sorted [2,4].

**Time and space:** O(n+m+k log k) time, O(n+k) space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(intersection(new int[]{4,1,2,2},new int[]{2,2,4}),new int[]{2,4}));` from the linked test class.

**Interview follow-up:** How would two sorted arrays allow O(n+m) time and O(1) extra space?

---


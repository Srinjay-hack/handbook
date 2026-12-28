# Strings — Java DSA Patterns

[Chapter 14 overview](README.md) · [Java implementation](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/strings/StringsProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/strings/StringsProblemsTest.java)

**Eight runnable Java 17 solutions.** Read each explanation, hand-trace the example, then implement from memory. Complexity assumes standard RAM model and excludes output unless specified. Tests validate listed cases only; add adversarial cases.

## Q287. Reverse string by code points

**Problem and contract.** Implement **Reverse string by code points** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Reverse UTF-16 char units directly (incorrect for surrogate pairs).

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static String reverseCodePoints(String s) {
    int[] a=s.codePoints().toArray();
    StringBuilder b=new StringBuilder();
    for(int i=a.length-1;i>=0;i--)b.appendCodePoint(a[i]);
    return b.toString();
}
```

**Why it works:** A😀B comprises three Unicode code points; reverse order → B😀A. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** A😀B comprises three Unicode code points; reverse order → B😀A.

**Time and space:** O(n) time, O(n) space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(reverseCodePoints("A😀B").equals("B😀A"));` from the linked test class.

**Interview follow-up:** How do grapheme clusters differ from code points?

---

## Q288. Valid palindrome ignoring punctuation

**Problem and contract.** Implement **Valid palindrome ignoring punctuation** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Clean filtered lowercase string and reverse O(n) space.

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static boolean palindrome(String s) {
    int l=0,r=s.length()-1;
    while(l<r) {
        int a=s.codePointAt(l),b=s.codePointBefore(r+1);
        if(!Character.isLetterOrDigit(a)) {
            l+=Character.charCount(a);
            continue;
        }
        if(!Character.isLetterOrDigit(b)) {
            r-=Character.charCount(b);
            continue;
        }
        if(Character.toLowerCase(a)!=Character.toLowerCase(b))return false;
        l+=Character.charCount(a);
        r-=Character.charCount(b);
    }
    return true;
}
```

**Why it works:** 'A man, a plan, a canal: Panama' → skip spaces/punctuation, match a..a, m..m until center. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** 'A man, a plan, a canal: Panama' → skip spaces/punctuation, match a..a, m..m until center.

**Time and space:** O(n) time, O(1) auxiliary space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(palindrome("A man, a plan, a canal: Panama") && !palindrome("race a car"));` from the linked test class.

**Interview follow-up:** What changes for full Unicode case-folding or combining marks?

---

## Q289. Longest common prefix

**Problem and contract.** Implement **Longest common prefix** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Compare every pair of prefixes character by character.

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static String prefix(String[] a) {
    if(a.length==0)return "";
    String p=a[0];
    for(int i=1;i<a.length;i++) {
        while(!a[i].startsWith(p))p=p.substring(0,p.length()-1);
    }
    return p;
}
```

**Why it works:** flower/flow → flow; compare flight → shorten to fl. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** flower/flow → flow; compare flight → shorten to fl.

**Time and space:** O(S) comparisons amortized for total text size; substring allocations vary by input.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(prefix(new String[]{"flower","flow","flight"}).equals("fl") && prefix(new String[]{}).isEmpty());` from the linked test class.

**Interview follow-up:** How do you handle null entries and millions of small strings?

---

## Q290. String compression

**Problem and contract.** Implement **String compression** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** For each position recount remaining characters O(n²).

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static String compress(String s) {
    StringBuilder b=new StringBuilder();
    for(int i=0;i<s.length();) {
        int j=i+1;
        while(j<s.length()&&s.charAt(j)==s.charAt(i))j++;
        b.append(s.charAt(i)).append(j-i);
        i=j;
    }
    return b.toString();
}
```

**Why it works:** aaabbc → a occurs 3, b occurs 2, c occurs 1 → a3b2c1. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** aaabbc → a occurs 3, b occurs 2, c occurs 1 → a3b2c1.

**Time and space:** O(n) time, O(n) output space; UTF-16 char runs by specification.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(compress("aaabbc").equals("a3b2c1") && compress("").isEmpty());` from the linked test class.

**Interview follow-up:** How would you compress Unicode code points and skip non-beneficial compression?

---

## Q291. Longest substring without repeating characters

**Problem and contract.** Implement **Longest substring without repeating characters** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** For every start, extend until duplicate O(n²).

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static int uniqueWindow(String s) {
    Map<Integer,Integer> last=new HashMap<>();
    int left=0,best=0,i=0;
    for(int cp:s.codePoints().toArray()) {
        Integer prev=last.put(cp,i);
        if(prev!=null)left=Math.max(left,prev+1);
        best=Math.max(best,i-left+1);
        i++;
    }
    return best;
}
```

**Why it works:** abcabcbb → windows abc (3), then bca and cab (3), duplicates push left. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** abcabcbb → windows abc (3), then bca and cab (3), duplicates push left.

**Time and space:** O(n) time, O(min(n,alphabet)) map space; length in Unicode code points.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(uniqueWindow("abcabcbb")==3 && uniqueWindow("😀a😀")==2);` from the linked test class.

**Interview follow-up:** Why must the left pointer never move backward?

---

## Q292. Remove adjacent duplicates

**Problem and contract.** Implement **Remove adjacent duplicates** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Repeated substring replacement until stable O(n²) or worse.

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static String removeAdjacent(String s) {
    StringBuilder b=new StringBuilder();
    for(char c:s.toCharArray()) {
        int n=b.length();
        if(n>0&&b.charAt(n-1)==c)b.deleteCharAt(n-1);
        else b.append(c);
    }
    return b.toString();
}
```

**Why it works:** abbaca → remove bb => aaca → remove aa => ca. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** abbaca → remove bb => aaca → remove aa => ca.

**Time and space:** O(n) time and O(n) space; compares UTF-16 char units.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(removeAdjacent("abbaca").equals("ca") && removeAdjacent("").isEmpty());` from the linked test class.

**Interview follow-up:** How would you remove runs of exactly k adjacent characters?

---

## Q293. Parse integer with overflow detection

**Problem and contract.** Implement **Parse integer with overflow detection** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Use Integer.parseInt with exception handling; manual unchecked accumulation may overflow.

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static OptionalInt parseIntStrict(String s) {
    if(s==null||s.isEmpty())return OptionalInt.empty();
    int i=0,sign=1;
    if(s.charAt(0)=='-'||s.charAt(0)=='+') {
        sign=s.charAt(0)=='-'?-1:1;
        i++;
    }
    if(i==s.length())return OptionalInt.empty();
    long n=0;
    for(;i<s.length();i++) {
        char c=s.charAt(i);
        if(c<'0'||c>'9')return OptionalInt.empty();
        n=n*10+c-'0';
        if(n>2147483648L)return OptionalInt.empty();
    }
    long v=n*sign;
    return v<Integer.MIN_VALUE||v>Integer.MAX_VALUE?OptionalInt.empty():OptionalInt.of((int)v);
}
```

**Why it works:** Parse -2147483648 using long magnitude, then apply sign and range check. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** Parse -2147483648 using long magnitude, then apply sign and range check.

**Time and space:** O(n) time, O(1) auxiliary space; ASCII decimal grammar.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(parseIntStrict("-2147483648").orElseThrow()==Integer.MIN_VALUE && parseIntStrict("2147483648").isEmpty());` from the linked test class.

**Interview follow-up:** Would you allow whitespace, decimal separators or Unicode digits?

---

## Q294. Check rotation

**Problem and contract.** Implement **Check rotation** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Try each cyclic shift and compare O(n²).

**Optimized solution (compilable method from the linked StringsProblems.java):**

```java
public static boolean rotation(String a,String b) {
    return a.length()==b.length()&&(a+a).contains(b);
}
```

**Why it works:** waterbottle repeated contains erbottlewat starting at index 3. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** waterbottle repeated contains erbottlewat starting at index 3.

**Time and space:** O(n) additional text allocation; substring search depends on String implementation (worst case may be O(n²)).

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(rotation("waterbottle","erbottlewat") && !rotation("abc","acb"));` from the linked test class.

**Interview follow-up:** What is the KMP-based O(n) worst-case alternative?

---


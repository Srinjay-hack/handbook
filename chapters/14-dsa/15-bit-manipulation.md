# Bit Manipulation — Java DSA

[Chapter 14](README.md) · [Java implementations](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/bitmanipulation/BitManipulationProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/bitmanipulation/BitManipulationProblemsTest.java)

Each method is Java 17 source; the baseline describes a different algorithm or search strategy, not necessarily a second runnable implementation. Complexity includes recursion/output distinctions.

## Q391. Single number among pairs

**Problem:** Implement Single number among pairs with an explicit input/output contract.

**Brute-force baseline:** Count each element using nested loops O(n²).

**Optimized runnable implementation:**

```java
public static int single(int[] a) {
    int x=0;
    for(int n:a)x^=n;
    return x;
}
```

**Invariant and dry run:** 4^1^2^1^2 = 4 because x^x=0.

**Complexity:** O(n) time, O(1) memory when every other number occurs exactly twice.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(single(new int[]{4,1,2,1,2})==4);`

**Interview follow-up:** What if values occur three times instead of twice?

---

## Q392. Count set bits

**Problem:** Implement Count set bits with an explicit input/output contract.

**Brute-force baseline:** Check all 32 bit positions O(32).

**Optimized runnable implementation:**

```java
public static int setBits(int x) {
    int count=0;
    while(x!=0) {
        x&=x-1;
        count++;
    }
    return count;
}
```

**Invariant and dry run:** 11 binary 1011: clear lowest set bit three times.

**Complexity:** O(number of set bits) time, O(1) space.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(setBits(11)==3 && setBits(-1)==32);`

**Interview follow-up:** Why does x&(x−1) clear lowest set bit?

---

## Q393. Is power of two

**Problem:** Implement Is power of two with an explicit input/output contract.

**Brute-force baseline:** Repeated division by two O(log n).

**Optimized runnable implementation:**

```java
public static boolean powerOfTwo(int n) {
    return n>0&&(n&(n-1))==0;
}
```

**Invariant and dry run:** 16 binary 10000 has one set bit; 12 binary 1100 has two.

**Complexity:** O(1) time/space.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(powerOfTwo(16) && !powerOfTwo(0) && !powerOfTwo(12));`

**Interview follow-up:** Why must zero and negative numbers be rejected?

---

## Q394. Missing number via XOR

**Problem:** Implement Missing number via XOR with an explicit input/output contract.

**Brute-force baseline:** Sort to locate gap O(n log n).

**Optimized runnable implementation:**

```java
public static int missingXor(int[] a) {
    int x=a.length;
    for(int i=0;i<a.length;i++)x^=i^a[i];
    return x;
}
```

**Invariant and dry run:** XOR all 0..n with present numbers; pairs cancel, missing remains.

**Complexity:** O(n) time, O(1) extra memory.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(missingXor(new int[]{3,0,1})==2);`

**Interview follow-up:** What if input contains duplicate values?

---

## Q395. Reverse 32 bits

**Problem:** Implement Reverse 32 bits with an explicit input/output contract.

**Brute-force baseline:** Build a 32-character string, reverse and parse.

**Optimized runnable implementation:**

```java
public static int reverseBits(int n) {
    int out=0;
    for(int i=0;i<32;i++) {
        out=(out<<1)|(n&1);
        n>>>=1;
    }
    return out;
}
```

**Invariant and dry run:** Bit0 of value1 moves to bit31, producing Integer.MIN_VALUE.

**Complexity:** O(32) time, O(1) auxiliary memory.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(reverseBits(1)==Integer.MIN_VALUE);`

**Interview follow-up:** Why use >>> instead of >>?

---

## Q396. Hamming distance

**Problem:** Implement Hamming distance with an explicit input/output contract.

**Brute-force baseline:** Compare 32 binary positions individually.

**Optimized runnable implementation:**

```java
public static int hamming(int x,int y) {
    return Integer.bitCount(x^y);
}
```

**Invariant and dry run:** 1=001 and 4=100 differ in two bit positions.

**Complexity:** O(1) for fixed-width int.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(hamming(1,4)==2 && hamming(7,7)==0);`

**Interview follow-up:** How would you compare arbitrary-length byte arrays?

---

## Q397. Subset masks

**Problem:** Implement Subset masks with an explicit input/output contract.

**Brute-force baseline:** Recursive include/exclude enumeration 2^n.

**Optimized runnable implementation:**

```java
public static List<Integer> masks(int n) {
    if(n<0||n>20)throw new IllegalArgumentException();
    List<Integer> out=new ArrayList<>();
    for(int mask=0;mask<(1<<n);mask++)out.add(mask);
    return out;
}
```

**Invariant and dry run:** n=3 yields masks binary 000 through 111.

**Complexity:** O(2^n) time and output space.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(masks(3).equals(List.of(0,1,2,3,4,5,6,7)));`

**Interview follow-up:** How do you extract indices of set bits efficiently?

---

## Q398. Sum without plus

**Problem:** Implement Sum without plus with an explicit input/output contract.

**Brute-force baseline:** Increment or decrement a once per unit of b O(|b|).

**Optimized runnable implementation:**

```java
public static int add(int a,int b) {
    while(b!=0) {
        int carry=(a&b)<<1;
        a=a^b;
        b=carry;
    }
    return a;
}
```

**Invariant and dry run:** 5^7 gives provisional bits; (5&7)<<1 carries until none.

**Complexity:** O(32) iterations worst-case, O(1) space for 32-bit integers.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(add(5,7)==12 && add(-2,1)==-1);`

**Interview follow-up:** What about overflow semantics of Java int addition?

---


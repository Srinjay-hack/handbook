# Binary Search — Java DSA Interview Patterns

[Chapter 14 overview](README.md) · [Runnable source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/binarysearch/BinarySearchProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/binarysearch/BinarySearchProblemsTest.java)

The source contains all eight methods. Tests prove the listed cases, not every possible input.

## Q319. Classic binary search

**Task:** Implement Classic binary search under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Linear scan O(n).

**Optimized Java 17 solution:**

```java
public static int find(int[] a,int x) {
    int l=0,r=a.length-1;
    while(l<=r) {
        int m=l+(r-l)/2;
        if(a[m]==x)return m;
        if(a[m]<x)l=m+1;
        else r=m-1;
    }
    return -1;
}
```

**Correctness invariant and dry run:** [1,3,5,7], target 5: mid index 1 (3) → search right → 5.

**Complexity:** O(log n) time, O(1) space, input sorted.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(find(new int[]{1,3,5,7},5)==2 && find(new int[]{1,3,5},4)==-1);`

**Interview follow-up:** What is the safe midpoint formula?

---

## Q320. Lower bound

**Task:** Implement Lower bound under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Scan until first >=x O(n).

**Optimized Java 17 solution:**

```java
public static int lowerBound(int[] a,int x) {
    int l=0,r=a.length;
    while(l<r) {
        int m=l+(r-l)/2;
        if(a[m]<x)l=m+1;
        else r=m;
    }
    return l;
}
```

**Correctness invariant and dry run:** [1,2,2,4], x=2 → first index whose value is not less than 2 is 1.

**Complexity:** O(log n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(lowerBound(new int[]{1,2,2,4},2)==1 && lowerBound(new int[]{1,2},9)==2);`

**Interview follow-up:** How do you derive upper bound with <=?

---

## Q321. First and last occurrence

**Task:** Implement First and last occurrence under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Scan entire array O(n).

**Optimized Java 17 solution:**

```java
public static int[] range(int[] a,int target) {
    int l=lowerBound(a,target);
    if(l==a.length||a[l]!=target)return new int[] {
        -1,-1
    };
    int r=l;
    int lo=l,hi=a.length;
    while(lo<hi) {
        int m=lo+(hi-lo)/2;
        if(a[m]<=target)lo=m+1;
        else hi=m;
    }
    r=lo-1;
    return new int[] {
        l,r
    };
}
```

**Correctness invariant and dry run:** First >=8 index 3; first >8 index 5 → [3,4].

**Complexity:** O(log n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(Arrays.equals(range(new int[]{5,7,7,8,8,10},8),new int[]{3,4}));`

**Interview follow-up:** How do half-open intervals prevent off-by-one bugs?

---

## Q322. Search rotated sorted array

**Task:** Implement Search rotated sorted array under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Linear scan O(n).

**Optimized Java 17 solution:**

```java
public static int rotatedIndex(int[] a,int target) {
    int l=0,r=a.length-1;
    while(l<=r) {
        int m=l+(r-l)/2;
        if(a[m]==target)return m;
        if(a[l]<=a[m]) {
            if(a[l]<=target&&target<a[m])r=m-1;
            else l=m+1;
        }
        else {
            if(a[m]<target&&target<=a[r])l=m+1;
            else r=m-1;
        }
    }
    return -1;
}
```

**Correctness invariant and dry run:** Left half 4..7 sorted, target 0 outside → search right 0..2.

**Complexity:** O(log n) time, O(1) space, distinct elements assumed.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(rotatedIndex(new int[]{4,5,6,7,0,1,2},0)==4);`

**Interview follow-up:** Why can duplicates degrade to linear time?

---

## Q323. Minimum rotated array

**Task:** Implement Minimum rotated array under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Scan for minimum O(n).

**Optimized Java 17 solution:**

```java
public static int rotatedMin(int[] a) {
    if(a.length==0)throw new IllegalArgumentException();
    int l=0,r=a.length-1;
    while(l<r) {
        int m=l+(r-l)/2;
        if(a[m]>a[r])l=m+1;
        else r=m;
    }
    return a[l];
}
```

**Correctness invariant and dry run:** [3,4,5,1,2], mid 5 greater than right 2 → minimum right.

**Complexity:** O(log n) time, O(1) space, distinct elements.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(rotatedMin(new int[]{3,4,5,1,2})==1);`

**Interview follow-up:** What must change if duplicate values are permitted?

---

## Q324. Integer square root

**Task:** Implement Integer square root under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Increment candidate until square exceeds x O(sqrt(x)).

**Optimized Java 17 solution:**

```java
public static int sqrtFloor(int x) {
    if(x<0)throw new IllegalArgumentException();
    int l=0,r=Math.min(x,46340);
    while(l<=r) {
        int m=l+(r-l)/2;
        long sq=(long)m*m;
        if(sq<=x)l=m+1;
        else r=m-1;
    }
    return r;
}
```

**Correctness invariant and dry run:** sqrt(8): 2²≤8, 3²>8 → 2.

**Complexity:** O(log x) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(sqrtFloor(8)==2 && sqrtFloor(Integer.MAX_VALUE)==46340);`

**Interview follow-up:** Why cast before multiplying to avoid overflow?

---

## Q325. Peak element index

**Task:** Implement Peak element index under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Check all indices for local maximum O(n).

**Optimized Java 17 solution:**

```java
public static int peak(int[] a) {
    if(a.length==0)throw new IllegalArgumentException();
    int l=0,r=a.length-1;
    while(l<r) {
        int m=l+(r-l)/2;
        if(a[m]<a[m+1])l=m+1;
        else r=m;
    }
    return l;
}
```

**Correctness invariant and dry run:** 1,2,3,1: climb if mid<next until peak index 2.

**Complexity:** O(log n) time, O(1) space; one peak allowed.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(peak(new int[]{1,2,3,1})==2);`

**Interview follow-up:** Does this require distinct neighbors?

---

## Q326. Ship packages within D days

**Task:** Implement Ship packages within D days under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Try every capacity linearly up to total weight.

**Optimized Java 17 solution:**

```java
public static int shipCapacity(int[] weights,int days) {
    if(days<=0||weights.length==0)throw new IllegalArgumentException();
    long low=0,high=0;
    for(int w:weights) {
        if(w<0)throw new IllegalArgumentException();
        low=Math.max(low,w);
        high+=w;
    }
    while(low<high) {
        long mid=low+(high-low)/2;
        int used=1;
        long load=0;
        for(int w:weights) {
            if(load+w>mid) {
                used++;
                load=0;
            }
            load+=w;
        }
        if(used<=days)high=mid;
        else low=mid+1;
    }
    return Math.toIntExact(low);
}
```

**Correctness invariant and dry run:** Capacity 3 → [1,2],[3],[1,1] uses 3≤4 days.

**Complexity:** O(n log(sum weights)) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(shipCapacity(new int[]{1,2,3,1,1},4)==3);`

**Interview follow-up:** Why is feasibility monotonic in capacity?

---


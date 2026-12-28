# Arrays — Java DSA Patterns

[Chapter 14 overview](README.md) · [Java implementation](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/arrays/ArraysProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/arrays/ArraysProblemsTest.java)

**Eight runnable Java 17 solutions.** Read each explanation, hand-trace the example, then implement from memory. Complexity assumes standard RAM model and excludes output unless specified. Tests validate listed cases only; add adversarial cases.

## Q279. Maximum subarray sum

**Problem and contract.** Implement **Maximum subarray sum** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Try every interval O(n²) sums (O(n³) without running sums).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static int maxSubarray(int[] a) {
    if(a.length==0)throw new IllegalArgumentException();
    int best=a[0],cur=0;
    for(int x:a) {
        cur=Math.max(x,cur+x);
        best=Math.max(best,cur);
    }
    return best;
}
```

**Why it works:** [-2,1,-3,4,-1,2,1] → restart at 4, extend with −1,2,1 → 6. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [-2,1,-3,4,-1,2,1] → restart at 4, extend with −1,2,1 → 6.

**Time and space:** O(n) time, O(1) space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(maxSubarray(new int[]{-2,1,-3,4,-1,2,1,-5,4})==6 && maxSubarray(new int[]{-5})==-5);` from the linked test class.

**Interview follow-up:** How would you return start/end indices and handle all-negative arrays?

---

## Q280. Product except self

**Problem and contract.** Implement **Product except self** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Nested multiplication excluding index O(n²); division fails for zero.

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static int[] products(int[] a) {
    int n=a.length;
    int[] out=new int[n];
    int p=1;
    for(int i=0;i<n;i++) {
        out[i]=p;
        p*=a[i];
    }
    p=1;
    for(int i=n-1;i>=0;i--) {
        out[i]*=p;
        p*=a[i];
    }
    return out;
}
```

**Why it works:** [1,2,3,4] → prefix [1,1,2,6], suffix multiply [24,12,8,6]. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [1,2,3,4] → prefix [1,1,2,6], suffix multiply [24,12,8,6].

**Time and space:** O(n) time, O(1) auxiliary space excluding output.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(products(new int[]{1,2,3,4}),new int[]{24,12,8,6}) && Arrays.equals(products(new int[]{0,2,0}),new int[]{0,0,0}));` from the linked test class.

**Interview follow-up:** How do two zeros change the result and what about integer overflow?

---

## Q281. Rotate array right

**Problem and contract.** Implement **Rotate array right** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Shift one position k times O(nk), or allocate a second array O(n).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static void rotate(int[] a,int k) {
    if(a.length==0)return;
    k=Math.floorMod(k,a.length);
    reverse(a,0,a.length-1);
    reverse(a,0,k-1);
    reverse(a,k,a.length-1);
}
private static void reverse(int[] a,int l,int r) {
    while(l<r) {
        int t=a[l];
        a[l++]=a[r];
        a[r--]=t;
    }
}
```

**Why it works:** Reverse [1,2,3,4,5] → [5,4,3,2,1], reverse first two and rest → [4,5,1,2,3]. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** Reverse [1,2,3,4,5] → [5,4,3,2,1], reverse first two and rest → [4,5,1,2,3].

**Time and space:** O(n) time, O(1) space; mutates input.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(rotateCopy(new int[]{1,2,3,4,5},2),new int[]{4,5,1,2,3}) && Arrays.equals(rotateCopy(new int[]{},3),new int[]{}));` from the linked test class.

**Interview follow-up:** Why use floorMod for negative rotations?

---

## Q282. Merge sorted arrays

**Problem and contract.** Implement **Merge sorted arrays** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Concatenate and sort O((m+n)log(m+n)).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static int[] merge(int[] a,int[] b) {
    int[] c=new int[a.length+b.length];
    int i=0,j=0,k=0;
    while(i<a.length&&j<b.length)c[k++]=a[i]<=b[j]?a[i++]:b[j++];
    while(i<a.length)c[k++]=a[i++];
    while(j<b.length)c[k++]=b[j++];
    return c;
}
```

**Why it works:** [1,3,3]+[2,3,4] → choose 1,2,3,3,3,4. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [1,3,3]+[2,3,4] → choose 1,2,3,3,3,4.

**Time and space:** O(m+n) time, O(m+n) output space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(merge(new int[]{1,3,3},new int[]{2,3,4}),new int[]{1,2,3,3,3,4}));` from the linked test class.

**Interview follow-up:** How would you merge in-place into a capacity-padded first array?

---

## Q283. Find missing number

**Problem and contract.** Implement **Find missing number** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Check every number against all elements O(n²); arithmetic sum risks overflow.

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static int missing(int[] a) {
    int x=a.length;
    for(int i=0;i<a.length;i++)x^=i^a[i];
    return x;
}
```

**Why it works:** Start XOR n then cancel each array value and corresponding index; only missing value survives. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** Start XOR n then cancel each array value and corresponding index; only missing value survives.

**Time and space:** O(n) time, O(1) space, assumes unique values 0..n with one missing.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(missing(new int[]{3,0,1})==2 && missing(new int[]{0})==1);` from the linked test class.

**Interview follow-up:** How do duplicates invalidate XOR assumptions?

---

## Q284. Move zeros to end

**Problem and contract.** Implement **Move zeros to end** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Repeated shifting O(n²).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static void moveZeros(int[] a) {
    int w=0;
    for(int x:a)if(x!=0)a[w++]=x;
    while(w<a.length)a[w++]=0;
}
```

**Why it works:** [0,1,0,3,12] → compact 1,3,12 then fill two zeros. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [0,1,0,3,12] → compact 1,3,12 then fill two zeros.

**Time and space:** O(n) time, O(1) space; stable order, mutates array.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(Arrays.equals(moved(new int[]{0,1,0,3,12}),new int[]{1,3,12,0,0}));` from the linked test class.

**Interview follow-up:** Why is this stable and how do you minimize writes?

---

## Q285. First duplicate value

**Problem and contract.** Implement **First duplicate value** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Compare each element with earlier ones O(n²).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static OptionalInt firstDuplicate(int[] a) {
    Set<Integer> seen=new HashSet<>();
    for(int v:a)if(!seen.add(v))return OptionalInt.of(v);
    return OptionalInt.empty();
}
```

**Why it works:** [2,1,3,1,2] → 2,1,3 inserted; second 1 is first repeated encounter. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [2,1,3,1,2] → 2,1,3 inserted; second 1 is first repeated encounter.

**Time and space:** O(n) average time, O(n) space.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(firstDuplicate(new int[]{2,1,3,1,2}).orElse(-1)==1 && firstDuplicate(new int[]{1,2}).isEmpty());` from the linked test class.

**Interview follow-up:** Does first duplicate mean earliest second occurrence or smallest repeated value?

---

## Q286. Majority element

**Problem and contract.** Implement **Majority element** in Java, using the input/output API shown below. Assume non-null inputs except where the code explicitly accepts null; duplicates, empties and overflow behavior should be discussed. Return values follow the documented method rather than a specific external judge convention.

**Brute force / baseline:** Frequency map O(n) space; naive nested counts O(n²).

**Optimized solution (compilable method from the linked ArraysProblems.java):**

```java
public static OptionalInt majority(int[] a) {
    int count=0,candidate=0;
    for(int v:a) {
        if(count==0)candidate=v;
        count+=v==candidate?1:-1;
    }
    if(a.length==0)return OptionalInt.empty();
    int occurrences=0;
    for(int v:a)if(v==candidate)occurrences++;
    return occurrences>a.length/2?OptionalInt.of(candidate):OptionalInt.empty();
}
```

**Why it works:** [2,2,1,2,3] → candidate 2, cancel minority votes, verify 3/5 > 1/2. The method maintains the relevant invariant at each iteration and updates the answer only after processing the current item.

**Dry run:** [2,2,1,2,3] → candidate 2, cancel minority votes, verify 3/5 > 1/2.

**Time and space:** O(n) time, O(1) space, verification pass required when no guarantee.

**Edge cases and common mistakes:** Empty input, duplicates, signed boundaries, Unicode or mutation semantics as applicable. Do not silently assume sorted input or integer arithmetic without stating the constraint.

**JUnit example:** `assertTrue(majority(new int[]{2,2,1,2,3}).orElse(-1)==2 && majority(new int[]{1,2,3}).isEmpty());` from the linked test class.

**Interview follow-up:** Why does Boyer–Moore need a second pass without a majority guarantee?

---


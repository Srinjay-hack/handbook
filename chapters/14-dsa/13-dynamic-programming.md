# Dynamic Programming — Java DSA

[Chapter 14](README.md) · [Java implementations](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/dp/DynamicProgrammingProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/dp/DynamicProgrammingProblemsTest.java)

Each method is Java 17 source; the baseline describes a different algorithm or search strategy, not necessarily a second runnable implementation. Complexity includes recursion/output distinctions.

## Q375. Climbing stairs

**Problem:** Implement Climbing stairs with an explicit input/output contract.

**Brute-force baseline:** Plain recursion T(n)=T(n−1)+T(n−2) exponential.

**Optimized runnable implementation:**

```java
public static long stairs(int n) {
    if(n<0)throw new IllegalArgumentException();
    if(n<=1)return 1;
    long a=1,b=1;
    for(int i=2;i<=n;i++) {
        long c=Math.addExact(a,b);
        a=b;
        b=c;
    }
    return b;
}
```

**Invariant and dry run:** For n=4: ways 1,1,2,3,5.

**Complexity:** O(n) time, O(1) space, overflows long beyond n=91 (Math.addExact).

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(stairs(4)==5 && stairs(0)==1);`

**Interview follow-up:** How would you return BigInteger for very large n?

---

## Q376. House robber

**Problem:** Implement House robber with an explicit input/output contract.

**Brute-force baseline:** Enumerate subsets of nonadjacent houses exponentially.

**Optimized runnable implementation:**

```java
public static long rob(int[] a) {
    long prev2=0,prev1=0;
    for(int x:a) {
        long next=Math.max(prev1,prev2+x);
        prev2=prev1;
        prev1=next;
    }
    return prev1;
}
```

**Invariant and dry run:** [2,7,9,3,1] → choose 2+9+1=12.

**Complexity:** O(n) time, O(1) space; chooses none if values negative.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(rob(new int[]{2,7,9,3,1})==12 && rob(new int[]{})==0);`

**Interview follow-up:** How do you adapt to circular houses?

---

## Q377. Coin change min coins

**Problem:** Implement Coin change min coins with an explicit input/output contract.

**Brute-force baseline:** Recursive exhaustive coin compositions exponential.

**Optimized runnable implementation:**

```java
public static int minCoins(int[] coins,int amount) {
    if(amount<0)throw new IllegalArgumentException();
    int[] dp=new int[amount+1];
    Arrays.fill(dp,amount+1);
    dp[0]=0;
    for(int v=1;v<=amount;v++)for(int coin:coins) {
        if(coin<=0)throw new IllegalArgumentException();
        if(coin<=v)dp[v]=Math.min(dp[v],dp[v-coin]+1);
    }
    return dp[amount]>amount?-1:dp[amount];
}
```

**Invariant and dry run:** 11 = 5+5+1 → three coins.

**Complexity:** O(amount*coins.length) time, O(amount) space.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(minCoins(new int[]{1,2,5},11)==3 && minCoins(new int[]{2},3)==-1);`

**Interview follow-up:** Why does greedy selecting largest coin fail for arbitrary denominations?

---

## Q378. Longest increasing subsequence

**Problem:** Implement Longest increasing subsequence with an explicit input/output contract.

**Brute-force baseline:** DP compare each previous value O(n²), O(n) memory.

**Optimized runnable implementation:**

```java
public static int lis(int[] a) {
    int[] tails=new int[a.length];
    int size=0;
    for(int x:a) {
        int l=0,r=size;
        while(l<r) {
            int m=l+(r-l)/2;
            if(tails[m]<x)l=m+1;
            else r=m;
        }
        tails[l]=x;
        if(l==size)size++;
    }
    return size;
}
```

**Invariant and dry run:** [2,3,7,18] yields length 4; tails store minimal ending values, not necessarily a valid final subsequence.

**Complexity:** O(n log n) time, O(n) tails memory.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(lis(new int[]{10,9,2,5,3,7,101,18})==4);`

**Interview follow-up:** How do you reconstruct the actual LIS?

---

## Q379. Longest common subsequence

**Problem:** Implement Longest common subsequence with an explicit input/output contract.

**Brute-force baseline:** Try all subsequences 2^n then search.

**Optimized runnable implementation:**

```java
public static int lcs(String a,String b) {
    int[] prev=new int[b.length()+1];
    for(int i=1;i<=a.length();i++) {
        int[] cur=new int[b.length()+1];
        for(int j=1;j<=b.length();j++)cur[j]=a.charAt(i-1)==b.charAt(j-1)?prev[j-1]+1:Math.max(prev[j],cur[j-1]);
        prev=cur;
    }
    return prev[b.length()];
}
```

**Invariant and dry run:** abcde vs ace → match a,c,e gives length 3.

**Complexity:** O(n*m) time, O(m) space for UTF-16 units.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(lcs("abcde","ace")==3);`

**Interview follow-up:** How to reconstruct the LCS with Hirschberg's algorithm?

---

## Q380. Unique paths grid

**Problem:** Implement Unique paths grid with an explicit input/output contract.

**Brute-force baseline:** Backtracking right/down exponential.

**Optimized runnable implementation:**

```java
public static long uniquePaths(int rows,int cols) {
    if(rows<1||cols<1)return 0;
    long[] dp=new long[cols];
    Arrays.fill(dp,1);
    for(int r=1;r<rows;r++)for(int c=1;c<cols;c++)dp[c]=Math.addExact(dp[c],dp[c-1]);
    return dp[cols-1];
}
```

**Invariant and dry run:** Paths to each cell = paths above + paths left; 3x7 → 28.

**Complexity:** O(rows*cols) time, O(cols) space; uses exact long overflow checks.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(uniquePaths(3,7)==28 && uniquePaths(1,1)==1);`

**Interview follow-up:** How do obstacles change transition and initialization?

---

## Q381. 0/1 knapsack value

**Problem:** Implement 0/1 knapsack value with an explicit input/output contract.

**Brute-force baseline:** Try all item subsets 2^n.

**Optimized runnable implementation:**

```java
public static int knapsack(int[] weights,int[] values,int capacity) {
    if(weights.length!=values.length||capacity<0)throw new IllegalArgumentException();
    int[] dp=new int[capacity+1];
    for(int i=0;i<weights.length;i++) {
        int w=weights[i],v=values[i];
        if(w<0)throw new IllegalArgumentException();
        for(int c=capacity;c>=w;c--)dp[c]=Math.max(dp[c],dp[c-w]+v);
    }
    return dp[capacity];
}
```

**Invariant and dry run:** Choose item weight1 value15 and weight3 value20 → value35.

**Complexity:** O(n*capacity) time, O(capacity) space; nonnegative weights.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(knapsack(new int[]{1,3,4},new int[]{15,20,30},4)==35);`

**Interview follow-up:** Why iterate capacities backward for 0/1 versus forward for unbounded?

---

## Q382. Edit distance

**Problem:** Implement Edit distance with an explicit input/output contract.

**Brute-force baseline:** Recursive insert/delete/replace search exponential.

**Optimized runnable implementation:**

```java
public static int editDistance(String a,String b) {
    int[] prev=new int[b.length()+1];
    for(int j=0;j<=b.length();j++)prev[j]=j;
    for(int i=1;i<=a.length();i++) {
        int[] cur=new int[b.length()+1];
        cur[0]=i;
        for(int j=1;j<=b.length();j++)cur[j]=a.charAt(i-1)==b.charAt(j-1)?prev[j-1]:1+Math.min(prev[j-1],Math.min(prev[j],cur[j-1]));
        prev=cur;
    }
    return prev[b.length()];
}
```

**Invariant and dry run:** horse → ros needs delete h, replace r, delete e (three edits).

**Complexity:** O(n*m) time, O(m) space.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(editDistance("horse","ros")==3 && editDistance("","abc")==3);`

**Interview follow-up:** How does Damerau–Levenshtein add transpositions?

---


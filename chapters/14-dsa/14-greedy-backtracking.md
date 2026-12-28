# Greedy Backtracking — Java DSA

[Chapter 14](README.md) · [Java implementations](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/greedybacktracking/GreedyBacktrackingProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/greedybacktracking/GreedyBacktrackingProblemsTest.java)

Each method is Java 17 source; the baseline describes a different algorithm or search strategy, not necessarily a second runnable implementation. Complexity includes recursion/output distinctions.

## Q383. Jump game reachability

**Problem:** Implement Jump game reachability with an explicit input/output contract.

**Brute-force baseline:** DFS explore every jump (exponential without memo).

**Optimized runnable implementation:**

```java
public static boolean canJump(int[] a) {
    int far=0;
    for(int i=0;i<a.length;i++) {
        if(i>far)return false;
        far=Math.max(far,i+a[i]);
    }
    return true;
}
```

**Invariant and dry run:** Reach index0→2, index1 extends far to4, goal reachable.

**Complexity:** O(n) time, O(1) space with nonnegative jump lengths.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(canJump(new int[]{2,3,1,1,4}) && !canJump(new int[]{3,2,1,0,4}));`

**Interview follow-up:** Why does farthest-reachable greedy dominate individual path choices?

---

## Q384. Minimum jumps

**Problem:** Implement Minimum jumps with an explicit input/output contract.

**Brute-force baseline:** BFS over indices O(n²) in dense jump graph.

**Optimized runnable implementation:**

```java
public static int minJumps(int[] a) {
    if(a.length<=1)return 0;
    int jumps=0,end=0,far=0;
    for(int i=0;i<a.length-1;i++) {
        if(i>far)return -1;
        far=Math.max(far,i+a[i]);
        if(i==end) {
            if(far==end)return -1;
            jumps++;
            end=far;
        }
    }
    return end>=a.length-1?jumps:-1;
}
```

**Invariant and dry run:** 0 reaches indices1–2; index1 extends next layer to4 → 2 jumps.

**Complexity:** O(n) time, O(1) space, nonnegative jumps.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(minJumps(new int[]{2,3,1,1,4})==2 && minJumps(new int[]{0,1})==-1);`

**Interview follow-up:** Why is this equivalent to BFS layers without storing a queue?

---

## Q385. Non-overlapping intervals deletions

**Problem:** Implement Non-overlapping intervals deletions with an explicit input/output contract.

**Brute-force baseline:** Try all interval subsets 2^n.

**Optimized runnable implementation:**

```java
public static int eraseOverlap(int[][] in) {
    int[][] a=in.clone();
    Arrays.sort(a,Comparator.comparingInt(x->x[1]));
    int end=Integer.MIN_VALUE,count=0;
    for(int[] x:a) {
        if(x[0]>=end)end=x[1];
        else count++;
    }
    return count;
}
```

**Invariant and dry run:** Keep [1,2],[2,3],[3,4], remove [1,3].

**Complexity:** O(n log n) time, O(n) shallow array copy; greedy by earliest finishing.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(eraseOverlap(new int[][]{{1,2},{2,3},{3,4},{1,3}})==1);`

**Interview follow-up:** Why sort by end rather than start?

---

## Q386. Merge overlapping intervals

**Problem:** Implement Merge overlapping intervals with an explicit input/output contract.

**Brute-force baseline:** Repeated pairwise merge scans O(n²).

**Optimized runnable implementation:**

```java
public static int[][] mergeIntervals(int[][] intervals) {
    if(intervals.length==0)return new int[0][];
    int[][] a=Arrays.stream(intervals).map(int[]::clone).toArray(int[][]::new);
    Arrays.sort(a,Comparator.comparingInt(x->x[0]));
    List<int[]> out=new ArrayList<>();
    int[] cur=a[0];
    for(int i=1;i<a.length;i++) {
        if(a[i][0]<=cur[1])cur[1]=Math.max(cur[1],a[i][1]);
        else {
            out.add(cur);
            cur=a[i];
        }
    }
    out.add(cur);
    return out.toArray(new int[0][]);
}
```

**Invariant and dry run:** [1,3] overlaps [2,6] → [1,6], [8,10] separate.

**Complexity:** O(n log n) sorting plus O(n) output.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(Arrays.deepEquals(mergeIntervals(new int[][]{{1,3},{2,6},{8,10}}),new int[][]{{1,6},{8,10}}));`

**Interview follow-up:** Does touching boundary count as overlap?

---

## Q387. Subsets power set

**Problem:** Implement Subsets power set with an explicit input/output contract.

**Brute-force baseline:** Enumerate every bit mask 2^n (also optimal output scale).

**Optimized runnable implementation:**

```java
public static List<List<Integer>> subsets(int[] a) {
    List<List<Integer>> out=new ArrayList<>();
    out.add(List.of());
    for(int x:a) {
        int size=out.size();
        for(int i=0;i<size;i++) {
            List<Integer> next=new ArrayList<>(out.get(i));
            next.add(x);
            out.add(next);
        }
    }
    return out;
}
```

**Invariant and dry run:** Start [{}], add1 → {},{1}; add2 → {},{1},{2},{1,2}.

**Complexity:** O(n*2^n) time and output size.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(subsets(new int[]{1,2}).size()==4 && subsets(new int[]{}).size()==1);`

**Interview follow-up:** How do you avoid duplicates when input contains repeated numbers?

---

## Q388. Generate balanced parentheses

**Problem:** Implement Generate balanced parentheses with an explicit input/output contract.

**Brute-force baseline:** Generate all 2^(2n) strings and filter valid.

**Optimized runnable implementation:**

```java
public static List<String> parentheses(int n) {
    if(n<0)throw new IllegalArgumentException();
    List<String> out=new ArrayList<>();
    gen(n,0,0,new StringBuilder(),out);
    return out;
}
private static void gen(int n,int open,int close,StringBuilder s,List<String> out) {
    if(s.length()==2*n) {
        out.add(s.toString());
        return;
    }
    if(open<n) {
        s.append('(');
        gen(n,open+1,close,s,out);
        s.deleteCharAt(s.length()-1);
    }
    if(close<open) {
        s.append(')');
        gen(n,open,close+1,s,out);
        s.deleteCharAt(s.length()-1);
    }
}
```

**Invariant and dry run:** For n=2 recurse '(' then '(' or ')' ensuring close≤open → (()),()().

**Complexity:** O(C_n*n) output time, O(n) recursion excluding output.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(parentheses(3).size()==5 && parentheses(0).equals(List.of("")));`

**Interview follow-up:** Why never open more than n or close more than opened?

---

## Q389. Permutations of distinct values

**Problem:** Implement Permutations of distinct values with an explicit input/output contract.

**Brute-force baseline:** Enumerate positions with 3 nested loops only for length 3.

**Optimized runnable implementation:**

```java
public static List<List<Integer>> permutations(int[] a) {
    List<List<Integer>> out=new ArrayList<>();
    perm(a,new boolean[a.length],new ArrayList<>(),out);
    return out;
}
private static void perm(int[] a,boolean[] used,List<Integer> cur,List<List<Integer>> out) {
    if(cur.size()==a.length) {
        out.add(new ArrayList<>(cur));
        return;
    }
    for(int i=0;i<a.length;i++)if(!used[i]) {
        used[i]=true;
        cur.add(a[i]);
        perm(a,used,cur,out);
        cur.remove(cur.size()-1);
        used[i]=false;
    }
}
```

**Invariant and dry run:** Choose first 1, then 2/3, backtrack; repeat for first 2 and 3.

**Complexity:** O(n!*n) output time and space, O(n) recursion excluding output.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(permutations(new int[]{1,2,3}).size()==6);`

**Interview follow-up:** How do you prevent duplicate permutations with repeated values?

---

## Q390. Combination sum reusable choices

**Problem:** Implement Combination sum reusable choices with an explicit input/output contract.

**Brute-force baseline:** Enumerate ordered sequences and deduplicate many combinations.

**Optimized runnable implementation:**

```java
public static List<List<Integer>> combinationSum(int[] nums,int target) {
    if(target<0)throw new IllegalArgumentException();
    int[] a=Arrays.stream(nums).distinct().sorted().toArray();
    for(int x:a)if(x<=0)throw new IllegalArgumentException();
    List<List<Integer>> out=new ArrayList<>();
    comb(a,0,target,new ArrayList<>(),out);
    return out;
}
private static void comb(int[] a,int start,int left,List<Integer> cur,List<List<Integer>> out) {
    if(left==0) {
        out.add(new ArrayList<>(cur));
        return;
    }
    for(int i=start;i<a.length&&a[i]<=left;i++) {
        cur.add(a[i]);
        comb(a,i,left-a[i],cur,out);
        cur.remove(cur.size()-1);
    }
}
```

**Invariant and dry run:** 7 → [7] or [2,2,3], two combinations.

**Complexity:** Exponential search in target/minValue; O(depth) recursion excluding output.

**Important edge cases:** Empty input, duplicate values, invalid dimensions/targets, mutation, numeric overflow and recursion depth as applicable. Don't claim polynomial behavior for inherently exponential output problems.

**JUnit example:** `assertTrue(combinationSum(new int[]{2,3,6,7},7).size()==2);`

**Interview follow-up:** Why allow recursive call at same index to reuse a candidate?

---


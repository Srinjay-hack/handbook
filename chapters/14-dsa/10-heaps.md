# Heaps — Java DSA Problems

[Chapter 14](README.md) · [Runnable Java 17 source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/heaps/HeapsProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/heaps/HeapsProblemsTest.java)

**Caveat:** Several trie prompts intentionally present baseline implementations and discuss trie optimizations as interview follow-ups. Complexity is for the **actual Java method shown**, not a hypothetical faster implementation. The graphs chapter uses BFS, DFS, Dijkstra and DSU; edge data is assumed well formed.

## Q351. Kth largest element

**Problem:** Implement Kth largest element, documenting data constraints and output conventions.

**Brute-force alternative:** Sort then take nth-from-end O(n log n).

**Runnable Java 17 method:**

```java
public static int kthLargest(int[] a,int k) {
    if(k<1||k>a.length)throw new IllegalArgumentException();
    PriorityQueue<Integer> pq=new PriorityQueue<>();
    for(int x:a) {
        pq.add(x);
        if(pq.size()>k)pq.poll();
    }
    return pq.peek();
}
```

**Explanation / dry run:** Keep 2 largest in min-heap: final heap {5,6}, root 5.

**Complexity of this implementation:** O(n log k) time and O(k) memory.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(kthLargest(new int[]{3,2,1,5,6,4},2)==5);`

**Interview follow-up:** Would quickselect improve average time and what about worst-case?

---

## Q352. Top K frequent numbers

**Problem:** Implement Top K frequent numbers, documenting data constraints and output conventions.

**Brute-force alternative:** Sort all distinct entries by count O(n log n).

**Runnable Java 17 method:**

```java
public static int[] topKFrequent(int[] a,int k) {
    Map<Integer,Integer> f=new HashMap<>();
    for(int x:a)f.merge(x,1,Integer::sum);
    if(k<0||k>f.size())throw new IllegalArgumentException();
    PriorityQueue<int[]> pq=new PriorityQueue<>((x,y)->x[1]!=y[1]?Integer.compare(x[1],y[1]):Integer.compare(y[0],x[0]));
    for(var e:f.entrySet()) {
        pq.add(new int[] {
            e.getKey(),e.getValue()
        }
        );
        if(pq.size()>k)pq.poll();
    }
    int[] out=new int[k];
    for(int i=k-1;i>=0;i--)out[i]=pq.poll()[0];
    return out;
}
```

**Explanation / dry run:** 1 count3, 2 count2, 3 count1 → top 2 are 1,2.

**Complexity of this implementation:** O(n+u log k) time and O(u+k) space, u distinct values.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(Arrays.equals(topKFrequent(new int[]{1,1,1,2,2,3},2),new int[]{1,2}));`

**Interview follow-up:** How to make deterministic tie-breaking and bucket-sort O(n)?

---

## Q353. Merge K sorted arrays

**Problem:** Implement Merge K sorted arrays, documenting data constraints and output conventions.

**Brute-force alternative:** Concatenate all elements then sort O(N log N).

**Runnable Java 17 method:**

```java
public static List<Integer> mergeK(int[][] arrays) {
    record Item(int value,int row,int col) {
    }
    PriorityQueue<Item> pq=new PriorityQueue<>(Comparator.comparingInt(Item::value));
    for(int i=0;i<arrays.length;i++)if(arrays[i].length>0)pq.add(new Item(arrays[i][0],i,0));
    List<Integer> out=new ArrayList<>();
    while(!pq.isEmpty()) {
        Item x=pq.poll();
        out.add(x.value());
        int next=x.col()+1;
        if(next<arrays[x.row()].length)pq.add(new Item(arrays[x.row()][next],x.row(),next));
    }
    return out;
}
```

**Explanation / dry run:** Start heap 1,1,2; pop each and push next from its array.

**Complexity of this implementation:** O(N log k) time, O(k) heap plus output.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(mergeK(new int[][]{{1,4},{1,3,5},{2}}).equals(List.of(1,1,2,3,4,5)));`

**Interview follow-up:** What happens if all arrays are empty?

---

## Q354. Median from data stream

**Problem:** Implement Median from data stream, documenting data constraints and output conventions.

**Brute-force alternative:** Sort all values on every insertion O(n log n) per insertion.

**Runnable Java 17 method:**

```java
public static final class MedianFinder {
    private final PriorityQueue<Integer> low=new PriorityQueue<>(Comparator.reverseOrder()),high=new PriorityQueue<>();
    public void add(int x) {
        low.add(x);
        high.add(low.poll());
        if(high.size()>low.size())low.add(high.poll());
    }
    public double median() {
        if(low.isEmpty())throw new NoSuchElementException();
        return low.size()==high.size()?((long)low.peek()+high.peek())/2.0:low.peek();
    }
}
```

**Explanation / dry run:** Insert 1,2 → 1.5; add 3 → lower half root 2 gives median 2.

**Complexity of this implementation:** O(log n) insertion, O(1) median, O(n) space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(medianCheck());`

**Interview follow-up:** Why cast to long before averaging integer extremes?

---

## Q355. K closest points to origin

**Problem:** Implement K closest points to origin, documenting data constraints and output conventions.

**Brute-force alternative:** Sort all points by distance O(n log n).

**Runnable Java 17 method:**

```java
public static int[][] closest(int[][] points,int k) {
    if(k<0||k>points.length)throw new IllegalArgumentException();
    PriorityQueue<int[]> pq=new PriorityQueue<>((a,b)->Long.compare(dist(b),dist(a)));
    for(int[] p:points) {
        pq.add(p.clone());
        if(pq.size()>k)pq.poll();
    }
    int[][] out=new int[k][];
    for(int i=k-1;i>=0;i--)out[i]=pq.poll();
    return out;
}
private static long dist(int[] p) {
    return (long)p[0]*p[0]+(long)p[1]*p[1];
}
```

**Explanation / dry run:** Distances 10 and 8; keep [-2,2].

**Complexity of this implementation:** O(n log k) time, O(k) heap space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(closest(new int[][]{{1,3},{-2,2}},1)[0][0]==-2);`

**Interview follow-up:** What if coordinates are near Integer.MAX_VALUE?

---

## Q356. Connect ropes minimum cost

**Problem:** Implement Connect ropes minimum cost, documenting data constraints and output conventions.

**Brute-force alternative:** Try all pair-merge orders exponentially.

**Runnable Java 17 method:**

```java
public static long ropes(int[] a) {
    PriorityQueue<Long> pq=new PriorityQueue<>();
    for(int x:a) {
        if(x<0)throw new IllegalArgumentException();
        pq.add((long)x);
    }
    long cost=0;
    while(pq.size()>1) {
        long s=pq.poll()+pq.poll();
        cost+=s;
        pq.add(s);
    }
    return cost;
}
```

**Explanation / dry run:** 2+3=5 cost5; 4+5=9 cost14; 6+9=15 total29.

**Complexity of this implementation:** O(n log n) time, O(n) space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(ropes(new int[]{4,3,2,6})==29);`

**Interview follow-up:** Why does greedy combining the two smallest work?

---

## Q357. Last stone weight

**Problem:** Implement Last stone weight, documenting data constraints and output conventions.

**Brute-force alternative:** Sort after every collision O(n²logn).

**Runnable Java 17 method:**

```java
public static int lastStone(int[] a) {
    PriorityQueue<Integer> pq=new PriorityQueue<>(Comparator.reverseOrder());
    for(int x:a)pq.add(x);
    while(pq.size()>1) {
        int x=pq.poll(),y=pq.poll();
        if(x!=y)pq.add(x-y);
    }
    return pq.isEmpty()?0:pq.poll();
}
```

**Explanation / dry run:** 8 and 7 become 1; continue until one weight remains.

**Complexity of this implementation:** O(n log n) time worst case, O(n) heap.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(lastStone(new int[]{2,7,4,1,8,1})==1);`

**Interview follow-up:** How do you adapt this if weights can be negative?

---

## Q358. Smallest range across K lists

**Problem:** Implement Smallest range across K lists, documenting data constraints and output conventions.

**Brute-force alternative:** Enumerate all possible endpoints O(N²).

**Runnable Java 17 method:**

```java
public static int[] smallestRange(List<List<Integer>> lists) {
    if(lists.isEmpty())throw new IllegalArgumentException();
    record I(int val,int row,int col) {
    }
    PriorityQueue<I> pq=new PriorityQueue<>(Comparator.comparingInt(I::val));
    int max=Integer.MIN_VALUE;
    for(int i=0;i<lists.size();i++) {
        if(lists.get(i).isEmpty())throw new IllegalArgumentException();
        int v=lists.get(i).get(0);
        pq.add(new I(v,i,0));
        max=Math.max(max,v);
    }
    int[] best= {
        0,0
    };
    long width=Long.MAX_VALUE;
    while(true) {
        I lo=pq.poll();
        long diff=(long)max-lo.val();
        if(diff<width) {
            width=diff;
            best=new int[] {
                lo.val(),max
            };
        }
        int next=lo.col()+1;
        if(next>=lists.get(lo.row()).size())break;
        int nv=lists.get(lo.row()).get(next);
        max=Math.max(max,nv);
        pq.add(new I(nv,lo.row(),next));
    }
    return best;
}
```

**Explanation / dry run:** Advance the list that supplied current minimum; best covering [20,24].

**Complexity of this implementation:** O(N log k) time, O(k) heap space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(Arrays.equals(smallestRange(List.of(List.of(4,10,15,24,26),List.of(0,9,12,20),List.of(5,18,22,30))),new int[]{20,24}));`

**Interview follow-up:** How do you break ties when two ranges have the same width?

---


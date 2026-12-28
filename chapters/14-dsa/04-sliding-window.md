# Sliding Window — Java DSA Interview Patterns

[Chapter 14 overview](README.md) · [Runnable source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/slidingwindow/SlidingWindowProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/slidingwindow/SlidingWindowProblemsTest.java)

The source contains all eight methods. Tests prove the listed cases, not every possible input.

## Q303. Maximum sum fixed window

**Task:** Implement Maximum sum fixed window under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Recompute sum for each window O(nk).

**Optimized Java 17 solution:**

```java
public static long maxFixedWindow(int[] a,int k) {
    if(k<1||k>a.length)throw new IllegalArgumentException();
    long sum=0;
    for(int i=0;i<k;i++)sum+=a[i];
    long best=sum;
    for(int i=k;i<a.length;i++) {
        sum+=a[i]-a[i-k];
        best=Math.max(best,sum);
    }
    return best;
}
```

**Correctness invariant and dry run:** Start 2+1+5=8, slide to 1+5+1=7, then 5+1+3=9.

**Complexity:** O(n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(maxFixedWindow(new int[]{2,1,5,1,3,2},3)==9);`

**Interview follow-up:** How does negative input affect max initialization?

---

## Q304. Minimum length sum at least target

**Task:** Implement Minimum length sum at least target under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Check every start/end prefix sum O(n²).

**Optimized Java 17 solution:**

```java
public static int minLengthAtLeast(int target,int[] a) {
    if(target<=0)throw new IllegalArgumentException();
    int left=0,best=Integer.MAX_VALUE;
    long sum=0;
    for(int right=0;right<a.length;right++) {
        if(a[right]<=0)throw new IllegalArgumentException("requires positives");
        sum+=a[right];
        while(sum>=target) {
            best=Math.min(best,right-left+1);
            sum-=a[left++];
        }
    }
    return best==Integer.MAX_VALUE?0:best;
}
```

**Correctness invariant and dry run:** [2,3,1,2,4,3], target 7: shrink once 4+3 produces length 2.

**Complexity:** O(n) time, O(1) space; strictly positive inputs.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(minLengthAtLeast(7,new int[]{2,3,1,2,4,3})==2 && minLengthAtLeast(20,new int[]{1,2,3})==0);`

**Interview follow-up:** Why does this algorithm fail for negative numbers?

---

## Q305. Longest at most K distinct

**Task:** Implement Longest at most K distinct under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Enumerate substrings and count distinct O(n²) or more.

**Optimized Java 17 solution:**

```java
public static int atMostKDistinct(String s,int k) {
    if(k<=0)return 0;
    int[] a=s.codePoints().toArray();
    Map<Integer,Integer> f=new HashMap<>();
    int left=0,best=0;
    for(int right=0;right<a.length;right++) {
        f.merge(a[right],1,Integer::sum);
        while(f.size()>k) {
            int v=a[left++];
            int n=f.get(v)-1;
            if(n==0)f.remove(v);
            else f.put(v,n);
        }
        best=Math.max(best,right-left+1);
    }
    return best;
}
```

**Correctness invariant and dry run:** eceba with k=2: 'ece' contains {e,c}, length 3.

**Complexity:** O(n) time, O(k) map entries, O(n) code-point array.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(atMostKDistinct("eceba",2)==3 && atMostKDistinct("aa",1)==2);`

**Interview follow-up:** How would you count exactly K distinct substrings using atMost(K)−atMost(K−1)?

---

## Q306. Minimum window containing characters

**Task:** Implement Minimum window containing characters under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Enumerate windows and count characters O(n² alphabet).

**Optimized Java 17 solution:**

```java
public static String minimumWindow(String s,String t) {
    if(t.isEmpty())return "";
    Map<Character,Integer> need=new HashMap<>();
    for(char c:t.toCharArray())need.merge(c,1,Integer::sum);
    int missing=t.length(),left=0,best=Integer.MAX_VALUE,start=0;
    for(int right=0;right<s.length();right++) {
        char c=s.charAt(right);
        int old=need.getOrDefault(c,0);
        if(old>0)missing--;
        need.put(c,old-1);
        while(missing==0) {
            if(right-left+1<best) {
                best=right-left+1;
                start=left;
            }
            char pop=s.charAt(left++);
            int n=need.getOrDefault(pop,0)+1;
            need.put(pop,n);
            if(n>0)missing++;
        }
    }
    return best==Integer.MAX_VALUE?"":s.substring(start,start+best);
}
```

**Correctness invariant and dry run:** ADOBECODEBANC: expand to cover ABC, then shrink until BANC is shortest.

**Complexity:** O(n+m) time, O(alphabet) space for UTF-16 code units.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(minimumWindow("ADOBECODEBANC","ABC").equals("BANC") && minimumWindow("a","aa").isEmpty());`

**Interview follow-up:** How would you support full Unicode code points rather than UTF-16 units?

---

## Q307. Longest ones after K flips

**Task:** Implement Longest ones after K flips under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Try each interval and count zeros O(n²).

**Optimized Java 17 solution:**

```java
public static int longestOnes(int[] a,int k) {
    if(k<0)throw new IllegalArgumentException();
    int left=0,zeros=0,best=0;
    for(int right=0;right<a.length;right++) {
        if(a[right]==0)zeros++;
        else if(a[right]!=1)throw new IllegalArgumentException("binary input");
        while(zeros>k)if(a[left++]==0)zeros--;
        best=Math.max(best,right-left+1);
    }
    return best;
}
```

**Correctness invariant and dry run:** Permit two zeros; largest valid window has six values.

**Complexity:** O(n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(longestOnes(new int[]{1,1,1,0,0,0,1,1,1,1,0},2)==6);`

**Interview follow-up:** Why is advancing left monotonically valid?

---

## Q308. Find anagram start indices

**Task:** Implement Find anagram start indices under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Sort each candidate substring O(n*m log m).

**Optimized Java 17 solution:**

```java
public static List<Integer> anagramIndices(String s,String p) {
    if(p.isEmpty()||p.length()>s.length())return List.of();
    int[] want=new int[65536],have=new int[65536];
    for(char c:p.toCharArray())want[c]++;
    List<Integer> res=new ArrayList<>();
    for(int i=0;i<s.length();i++) {
        have[s.charAt(i)]++;
        if(i>=p.length())have[s.charAt(i-p.length())]--;
        if(i+1>=p.length()&&Arrays.equals(have,want))res.add(i+1-p.length());
    }
    return res;
}
```

**Correctness invariant and dry run:** Window 'cba' matches 'abc', and 'bac' at index 6 matches.

**Complexity:** O(n*U) time with U=65536 due full histogram equality, O(U) space; optimize to O(n+U) with match counter.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(anagramIndices("cbaebabacd","abc").equals(List.of(0,6)));`

**Interview follow-up:** How can a mismatch counter eliminate the full histogram comparison?

---

## Q309. Maximum consecutive fruits

**Task:** Implement Maximum consecutive fruits under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Check each subarray for at most 2 types O(n²).

**Optimized Java 17 solution:**

```java
public static int fruitBaskets(int[] a) {
    Map<Integer,Integer> f=new HashMap<>();
    int left=0,best=0;
    for(int right=0;right<a.length;right++) {
        f.merge(a[right],1,Integer::sum);
        while(f.size()>2) {
            int x=a[left++],n=f.get(x)-1;
            if(n==0)f.remove(x);
            else f.put(x,n);
        }
        best=Math.max(best,right-left+1);
    }
    return best;
}
```

**Correctness invariant and dry run:** 1,2,1,2 fits two baskets length 4; adding 3 forces shrink.

**Complexity:** O(n) time, O(1) distinct map entries.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(fruitBaskets(new int[]{1,2,1,2,3})==4);`

**Interview follow-up:** How would you generalize to at most K types?

---

## Q310. Longest repeating char replacement

**Task:** Implement Longest repeating char replacement under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Try all substrings, count highest character O(n²*alphabet).

**Optimized Java 17 solution:**

```java
public static int repeatingReplacement(String s,int k) {
    if(k<0)throw new IllegalArgumentException();
    int[] f=new int[26];
    int left=0,max=0,best=0;
    for(int right=0;right<s.length();right++) {
        char c=s.charAt(right);
        if(c<'A'||c>'Z')throw new IllegalArgumentException("uppercase A-Z only");
        max=Math.max(max,++f[c-'A']);
        while(right-left+1-max>k)f[s.charAt(left++)-'A']--;
        best=Math.max(best,right-left+1);
    }
    return best;
}
```

**Correctness invariant and dry run:** AABA → replacing B with A gives length 4.

**Complexity:** O(n) time, O(1) space for uppercase alphabet.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(repeatingReplacement("AABABBA",1)==4);`

**Interview follow-up:** Why can the max-frequency counter remain stale without harming the final maximum?

---


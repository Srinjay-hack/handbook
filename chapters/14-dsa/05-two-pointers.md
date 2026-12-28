# Two Pointers — Java DSA Interview Patterns

[Chapter 14 overview](README.md) · [Runnable source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/twopointers/TwoPointersProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/twopointers/TwoPointersProblemsTest.java)

The source contains all eight methods. Tests prove the listed cases, not every possible input.

## Q311. Sorted two sum

**Task:** Implement Sorted two sum under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Nested scan O(n²).

**Optimized Java 17 solution:**

```java
public static int[] sortedTwoSum(int[] a,int target) {
    int l=0,r=a.length-1;
    while(l<r) {
        long sum=(long)a[l]+a[r];
        if(sum==target)return new int[] {
            l,r
        };
        if(sum<target)l++;
        else r--;
    }
    return new int[0];
}
```

**Correctness invariant and dry run:** 2+15 too high; move right until 2+7=9.

**Complexity:** O(n) time, O(1) space; sorted ascending assumption.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(Arrays.equals(sortedTwoSum(new int[]{2,7,11,15},9),new int[]{0,1}));`

**Interview follow-up:** Why use long for the sum?

---

## Q312. Three sum unique triplets

**Task:** Implement Three sum unique triplets under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Three nested loops O(n³) plus dedup.

**Optimized Java 17 solution:**

```java
public static List<List<Integer>> threeSum(int[] a) {
    int[] b=a.clone();
    Arrays.sort(b);
    List<List<Integer>> out=new ArrayList<>();
    for(int i=0;i<b.length-2;i++) {
        if(i>0&&b[i]==b[i-1])continue;
        int l=i+1,r=b.length-1;
        while(l<r) {
            long sum=(long)b[i]+b[l]+b[r];
            if(sum==0) {
                out.add(List.of(b[i],b[l],b[r]));
                int lv=b[l],rv=b[r];
                while(l<r&&b[l]==lv)l++;
                while(l<r&&b[r]==rv)r--;
            }
            else if(sum<0)l++;
            else r--;
        }
    }
    return out;
}
```

**Correctness invariant and dry run:** Sorted [-4,-1,-1,0,1,2] → [-1,-1,2] and [-1,0,1].

**Complexity:** O(n²) time after sorting, O(n) copy + output.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(threeSum(new int[]{-1,0,1,2,-1,-4}).size()==2 && threeSum(new int[]{0,0,0,0}).equals(List.of(List.of(0,0,0))));`

**Interview follow-up:** How do you guarantee unique triples?

---

## Q313. Container with most water

**Task:** Implement Container with most water under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Try all pairs O(n²).

**Optimized Java 17 solution:**

```java
public static long maxWater(int[] h) {
    int l=0,r=h.length-1;
    long best=0;
    while(l<r) {
        best=Math.max(best,(long)(r-l)*Math.min(h[l],h[r]));
        if(h[l]<=h[r])l++;
        else r--;
    }
    return best;
}
```

**Correctness invariant and dry run:** Heights 8 at index 1 and 7 at index 8 → 7*7=49.

**Complexity:** O(n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(maxWater(new int[]{1,8,6,2,5,4,8,3,7})==49);`

**Interview follow-up:** Why move the shorter boundary?

---

## Q314. Remove duplicates sorted array

**Task:** Implement Remove duplicates sorted array under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Allocate a Set/array O(n) extra memory.

**Optimized Java 17 solution:**

```java
public static int removeDuplicates(int[] a) {
    if(a.length==0)return 0;
    int w=1;
    for(int r=1;r<a.length;r++)if(a[r]!=a[w-1])a[w++]=a[r];
    return w;
}
```

**Correctness invariant and dry run:** [1,1,2,2,3] → overwrite prefix [1,2,3], length 3.

**Complexity:** O(n) time, O(1) extra space, mutates prefix.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(dedupCheck(new int[]{1,1,2,2,3}) && removeDuplicates(new int[]{})==0);`

**Interview follow-up:** What if at most two duplicates are allowed?

---

## Q315. Sort colors

**Task:** Implement Sort colors under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Sort O(n log n) or counting pass O(n) time and fixed space.

**Optimized Java 17 solution:**

```java
public static void sortColors(int[] a) {
    int l=0,i=0,r=a.length-1;
    while(i<=r) {
        if(a[i]==0) {
            swap(a,l++,i++);
        }
        else if(a[i]==1)i++;
        else if(a[i]==2)swap(a,i,r--);
        else throw new IllegalArgumentException("0,1,2 only");
    }
}
private static void swap(int[] a,int i,int j) {
    int t=a[i];
    a[i]=a[j];
    a[j]=t;
}
```

**Correctness invariant and dry run:** [2,0,2,1,1,0] → partition 0s at left, 2s at right, 1s middle.

**Complexity:** O(n) time, O(1) space; Dutch National Flag.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(sortColorsCheck(new int[]{2,0,2,1,1,0}));`

**Interview follow-up:** Why must i not advance after swapping with right?

---

## Q316. Trapping rain water

**Task:** Implement Trapping rain water under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** For each position scan max left/right O(n²).

**Optimized Java 17 solution:**

```java
public static long trappedWater(int[] h) {
    int l=0,r=h.length-1,leftMax=0,rightMax=0;
    long sum=0;
    while(l<r) {
        if(h[l]<=h[r]) {
            leftMax=Math.max(leftMax,h[l]);
            sum+=leftMax-h[l++];
        }
        else {
            rightMax=Math.max(rightMax,h[r]);
            sum+=rightMax-h[r--];
        }
    }
    return sum;
}
```

**Correctness invariant and dry run:** At low valleys between walls, accumulate min(boundaries)-height → 6.

**Complexity:** O(n) time, O(1) space.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(trappedWater(new int[]{0,1,0,2,1,0,1,3,2,1,2,1})==6);`

**Interview follow-up:** Why is the shorter current side safe to finalize?

---

## Q317. Valid palindrome after one deletion

**Task:** Implement Valid palindrome after one deletion under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Try removing every possible char, checking palindrome O(n²).

**Optimized Java 17 solution:**

```java
public static boolean validOneRemoval(String s) {
    int l=0,r=s.length()-1;
    while(l<r) {
        if(s.charAt(l)!=s.charAt(r))return palRange(s,l+1,r)||palRange(s,l,r-1);
        l++;
        r--;
    }
    return true;
}
private static boolean palRange(String s,int l,int r) {
    while(l<r)if(s.charAt(l++)!=s.charAt(r--))return false;
    return true;
}
```

**Correctness invariant and dry run:** abca mismatches b vs c; remove b or c → aca/aba.

**Complexity:** O(n) time, O(1) space; UTF-16 code units.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(validOneRemoval("abca") && !validOneRemoval("abc"));`

**Interview follow-up:** How do code points change this for supplementary characters?

---

## Q318. Squares of sorted array

**Task:** Implement Squares of sorted array under the preconditions implied by the method and state the precise return contract.

**Brute-force/baseline:** Square then sort O(n log n).

**Optimized Java 17 solution:**

```java
public static int[] sortedSquares(int[] a) {
    int[] out=new int[a.length];
    int l=0,r=a.length-1;
    for(int w=a.length-1;w>=0;w--) {
        long lv=(long)a[l]*a[l],rv=(long)a[r]*a[r];
        out[w]=(int)Math.max(lv,rv);
        if(lv>rv)l++;
        else r--;
    }
    return out;
}
```

**Correctness invariant and dry run:** -4²=16, 10²=100 → write 100 at end, then 16.

**Complexity:** O(n) time, O(n) result; assumes squared values fit int.

**Edge cases:** Explicitly test empty inputs, repeated values, invalid k/target, signed overflow, and assumptions such as positive-only arrays or sortedness as applicable. Mutating methods modify their arguments.

**Runnable JUnit assertion:** `assertTrue(Arrays.equals(sortedSquares(new int[]{-4,-1,0,3,10}),new int[]{0,1,9,16,100}));`

**Interview follow-up:** Would using long[] avoid overflow for Integer.MIN_VALUE?

---


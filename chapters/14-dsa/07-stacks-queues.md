# Stacks Queues — Java DSA

[Chapter 14](README.md) · [Source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/stacksqueues/StacksQueuesProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/stacksqueues/StacksQueuesProblemsTest.java)

All eight solutions are Java 17 code in the linked source. Linked-list and tree helpers define the sample node types.

## Q327. Valid parentheses

**Interview prompt:** Implement Valid parentheses, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Repeatedly remove adjacent matching bracket pairs O(n²).

**Optimized implementation:**

```java
public static boolean validBrackets(String s) {
    Deque<Character> d=new ArrayDeque<>();
    for(char c:s.toCharArray()) {
        if(c=='('||c=='['||c=='{')d.push(c);
        else if(c==')'||c==']'||c=='}') {
            if(d.isEmpty())return false;
            char x=d.pop();
            if(c==')'&&x!='('||c==']'&&x!='['||c=='}'&&x!='{')return false;
        }
        else return false;
    }
    return d.isEmpty();
}
```

**Dry run and invariant:** Push ( then [ then ]; pop [ then continue, end with empty stack.

**Complexity:** O(n) time, O(n) stack space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(validBrackets("([]{})") && !validBrackets("([)]"));`

**Follow-up:** Why is a stack necessary for nested structure?

---

## Q328. Next greater element to right

**Interview prompt:** Implement Next greater element to right, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Scan rightward for each element O(n²).

**Optimized implementation:**

```java
public static int[] nextGreater(int[] a) {
    int[] out=new int[a.length];
    Arrays.fill(out,-1);
    Deque<Integer> stack=new ArrayDeque<>();
    for(int i=0;i<a.length;i++) {
        while(!stack.isEmpty()&&a[i]>a[stack.peek()])out[stack.pop()]=a[i];
        stack.push(i);
    }
    return out;
}
```

**Dry run and invariant:** For 2,1,2,4,3: 2 waits until 4, 1 resolves at 2.

**Complexity:** O(n) time and O(n) stack space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(nextGreater(new int[]{2,1,2,4,3}),new int[]{4,2,4,-1,-1}));`

**Follow-up:** Why must the stack contain indices rather than values?

---

## Q329. Daily temperatures

**Interview prompt:** Implement Daily temperatures, define input assumptions and justify the trade-offs.

**Brute-force baseline:** For each day scan future temperatures O(n²).

**Optimized implementation:**

```java
public static int[] dailyTemperatures(int[] t) {
    int[] out=new int[t.length];
    Deque<Integer> stack=new ArrayDeque<>();
    for(int i=0;i<t.length;i++) {
        while(!stack.isEmpty()&&t[i]>t[stack.peek()]) {
            int j=stack.pop();
            out[j]=i-j;
        }
        stack.push(i);
    }
    return out;
}
```

**Dry run and invariant:** Temperature 75 at index 2 waits until 76 at index 6 → 4 days.

**Complexity:** O(n) time, O(n) space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(dailyTemperatures(new int[]{73,74,75,71,69,72,76,73}),new int[]{1,1,4,2,1,1,0,0}));`

**Follow-up:** How is the decreasing monotonic stack maintained?

---

## Q330. Evaluate reverse Polish notation

**Interview prompt:** Implement Evaluate reverse Polish notation, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Build expression tree, then evaluate; extra structure required.

**Optimized implementation:**

```java
public static int evalRpn(String[] tokens) {
    Deque<Integer> stack=new ArrayDeque<>();
    for(String t:tokens) {
        if(t.equals("+")||t.equals("-")||t.equals("*")||t.equals("/")) {
            int b=stack.pop(),a=stack.pop();
            stack.push(switch(t) {
                case "+"->a+b;case "-"->a-b;case "*"->a*b;default->a/b;
            }
            );
        }
        else stack.push(Integer.parseInt(t));
    }
    if(stack.size()!=1)throw new IllegalArgumentException();
    return stack.pop();
}
```

**Dry run and invariant:** Push 2,1 → + produces 3; push 3, multiply → 9.

**Complexity:** O(n) time, O(n) stack space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(evalRpn(new String[]{"2","1","+","3","*"})==9);`

**Follow-up:** Why is subtraction's operand order important?

---

## Q331. Largest rectangle histogram

**Interview prompt:** Implement Largest rectangle histogram, define input assumptions and justify the trade-offs.

**Brute-force baseline:** For every bar extend left/right until shorter O(n²).

**Optimized implementation:**

```java
public static long largestRectangle(int[] h) {
    Deque<Integer> st=new ArrayDeque<>();
    long best=0;
    for(int i=0;i<=h.length;i++) {
        int value=i==h.length?0:h[i];
        while(!st.isEmpty()&&value<h[st.peek()]) {
            int idx=st.pop(),left=st.isEmpty()?0:st.peek()+1;
            best=Math.max(best,(long)h[idx]*(i-left));
        }
        st.push(i);
    }
    return best;
}
```

**Dry run and invariant:** Bars 5 and 6 at indices 2,3 support area 5*2=10.

**Complexity:** O(n) time and O(n) stack space, heights nonnegative.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(largestRectangle(new int[]{2,1,5,6,2,3})==10);`

**Follow-up:** Why add a sentinel bar of height 0?

---

## Q332. Min stack

**Interview prompt:** Implement Min stack, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Compute minimum by scanning all items O(n) per query.

**Optimized implementation:**

```java
public static final class MinStack {
    private final Deque<Integer> stack=new ArrayDeque<>(),mins=new ArrayDeque<>();
    public void push(int v) {
        stack.push(v);
        mins.push(mins.isEmpty()?v:Math.min(v,mins.peek()));
    }
    public int pop() {
        mins.pop();
        return stack.pop();
    }
    public int min() {
        return mins.peek();
    }
}
```

**Dry run and invariant:** Push 3,1,2 → minima 3,1,1; pop 2 leaves min 1.

**Complexity:** O(1) push/pop/min and O(n) space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(minStackCheck());`

**Follow-up:** What occurs on empty stack and how to enforce explicit exceptions?

---

## Q333. Queue using two stacks

**Interview prompt:** Implement Queue using two stacks, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Move all items between stacks every dequeue O(n) per operation.

**Optimized implementation:**

```java
public static final class TwoStackQueue {
    private final Deque<Integer> in=new ArrayDeque<>(),out=new ArrayDeque<>();
    public void offer(int v) {
        in.push(v);
    }
    public int poll() {
        if(out.isEmpty())while(!in.isEmpty())out.push(in.pop());
        return out.pop();
    }
    public boolean isEmpty() {
        return in.isEmpty()&&out.isEmpty();
    }
}
```

**Dry run and invariant:** Enqueue 1,2,3; first dequeue reverses into out, yielding 1 then 2.

**Complexity:** Amortized O(1) per enqueue/dequeue; O(n) space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(queueCheck());`

**Follow-up:** Why is total movement at most twice per item?

---

## Q334. Sliding window maximum

**Interview prompt:** Implement Sliding window maximum, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Find max of every k-window O(nk).

**Optimized implementation:**

```java
public static int[] windowMax(int[] a,int k) {
    if(k<1||k>a.length)throw new IllegalArgumentException();
    int[] out=new int[a.length-k+1];
    Deque<Integer> dq=new ArrayDeque<>();
    for(int i=0;i<a.length;i++) {
        while(!dq.isEmpty()&&dq.peekFirst()<=i-k)dq.pollFirst();
        while(!dq.isEmpty()&&a[dq.peekLast()]<=a[i])dq.pollLast();
        dq.addLast(i);
        if(i>=k-1)out[i-k+1]=a[dq.peekFirst()];
    }
    return out;
}
```

**Dry run and invariant:** Maintain decreasing indices, drop those outside k, front gives each max.

**Complexity:** O(n) time, O(k) deque space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(windowMax(new int[]{1,3,-1,-3,5,3,6,7},3),new int[]{3,3,5,5,6,7}));`

**Follow-up:** Why use a deque instead of a priority queue?

---


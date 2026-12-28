# Linked Lists — Java DSA

[Chapter 14](README.md) · [Source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/linkedlists/LinkedListsProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/linkedlists/LinkedListsProblemsTest.java)

All eight solutions are Java 17 code in the linked source. Linked-list and tree helpers define the sample node types.

## Q335. Reverse singly linked list

**Interview prompt:** Implement Reverse singly linked list, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Copy values to list and rebuild in reverse O(n) space.

**Optimized implementation:**

```java
public static Node reverse(Node head) {
    Node prev=null;
    while(head!=null) {
        Node next=head.next;
        head.next=prev;
        prev=head;
        head=next;
    }
    return prev;
}
```

**Dry run and invariant:** 1→2→3: redirect each next to predecessor, yielding 3→2→1.

**Complexity:** O(n) time, O(1) auxiliary space; mutates links.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(toArray(reverse(list(1,2,3))),new int[]{3,2,1}));`

**Follow-up:** How do you reverse recursively, and what is its stack complexity?

---

## Q336. Detect cycle Floyd

**Interview prompt:** Implement Detect cycle Floyd, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Store every visited node in HashSet O(n) space.

**Optimized implementation:**

```java
public static boolean hasCycle(Node head) {
    Node slow=head,fast=head;
    while(fast!=null&&fast.next!=null) {
        slow=slow.next;
        fast=fast.next.next;
        if(slow==fast)return true;
    }
    return false;
}
```

**Dry run and invariant:** Slow moves 1 hop; fast 2; they meet only when cycle exists.

**Complexity:** O(n) time, O(1) auxiliary space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(cycleCheck());`

**Follow-up:** How do you find cycle entry after a meeting?

---

## Q337. Middle node

**Interview prompt:** Implement Middle node, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Count length then traverse again O(n) time.

**Optimized implementation:**

```java
public static Node middle(Node head) {
    Node slow=head,fast=head;
    while(fast!=null&&fast.next!=null) {
        slow=slow.next;
        fast=fast.next.next;
    }
    return slow;
}
```

**Dry run and invariant:** For five nodes slow reaches third as fast reaches end.

**Complexity:** O(n) time, O(1) space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(middle(list(1,2,3,4,5)).val==3 && middle(list(1,2,3,4)).val==3);`

**Follow-up:** Which middle is returned for even length?

---

## Q338. Merge two sorted lists

**Interview prompt:** Implement Merge two sorted lists, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Collect all nodes then sort values O(nlogn) extra structure.

**Optimized implementation:**

```java
public static Node merge(Node a,Node b) {
    Node dummy=new Node(0),tail=dummy;
    while(a!=null&&b!=null) {
        if(a.val<=b.val) {
            tail.next=a;
            a=a.next;
        }
        else {
            tail.next=b;
            b=b.next;
        }
        tail=tail.next;
    }
    tail.next=a!=null?a:b;
    return dummy.next;
}
```

**Dry run and invariant:** Pick smaller head repeatedly until one list exhausted; splice remainder.

**Complexity:** O(m+n) time, O(1) additional space; reuses nodes.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(toArray(merge(list(1,2,4),list(1,3,4))),new int[]{1,1,2,3,4,4}));`

**Follow-up:** What if lists share a tail or contain cycles?

---

## Q339. Remove nth node from end

**Interview prompt:** Implement Remove nth node from end, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Count length then remove on second pass.

**Optimized implementation:**

```java
public static Node removeNth(Node head,int n) {
    if(n<1)throw new IllegalArgumentException();
    Node dummy=new Node(0);
    dummy.next=head;
    Node fast=dummy,slow=dummy;
    for(int i=0;i<n;i++) {
        fast=fast.next;
        if(fast==null)throw new IllegalArgumentException();
    }
    while(fast.next!=null) {
        fast=fast.next;
        slow=slow.next;
    }
    slow.next=slow.next.next;
    return dummy.next;
}
```

**Dry run and invariant:** Advance fast by 2; move both until fast last, remove 4.

**Complexity:** O(n) time, O(1) space, n must be in 1..size.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(toArray(removeNth(list(1,2,3,4,5),2)),new int[]{1,2,3,5}));`

**Follow-up:** Why use a dummy node when deleting the head?

---

## Q340. Palindrome linked list

**Interview prompt:** Implement Palindrome linked list, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Reverse a copied entire list then compare O(n) space.

**Optimized implementation:**

```java
public static boolean palindrome(Node head) {
    List<Integer> a=new ArrayList<>();
    for(Node p=head;p!=null;p=p.next)a.add(p.val);
    for(int l=0,r=a.size()-1;l<r;l++,r--)if(!a.get(l).equals(a.get(r)))return false;
    return true;
}
```

**Dry run and invariant:** 1,2,2,1 → pairs (1,1),(2,2) match.

**Complexity:** O(n) time, O(n) space; preserves input list.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(palindrome(list(1,2,2,1)) && !palindrome(list(1,2,3)));`

**Follow-up:** Can you reverse the second half in place and restore the list?

---

## Q341. Intersection of linked lists

**Interview prompt:** Implement Intersection of linked lists, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Store addresses in HashSet O(m+n) space.

**Optimized implementation:**

```java
public static Node intersection(Node a,Node b) {
    Node p=a,q=b;
    while(p!=q) {
        p=p==null?b:p.next;
        q=q==null?a:q.next;
    }
    return p;
}
```

**Dry run and invariant:** Pointers switch heads on null and traverse equal combined lengths.

**Complexity:** O(m+n) time, O(1) space; identity, not matching values.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(intersectionCheck());`

**Follow-up:** What happens if either list contains a cycle?

---

## Q342. Add two numbers reversed digits

**Interview prompt:** Implement Add two numbers reversed digits, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Convert lists to integers (overflows on long inputs).

**Optimized implementation:**

```java
public static Node addNumbers(Node a,Node b) {
    Node dummy=new Node(0),t=dummy;
    int carry=0;
    while(a!=null||b!=null||carry!=0) {
        int sum=carry+(a==null?0:a.val)+(b==null?0:b.val);
        t.next=new Node(sum%10);
        t=t.next;
        carry=sum/10;
        if(a!=null)a=a.next;
        if(b!=null)b=b.next;
    }
    return dummy.next;
}
```

**Dry run and invariant:** 342+465=807, reversed digits [7,0,8].

**Complexity:** O(max(m,n)) time and output space.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(Arrays.equals(toArray(addNumbers(list(2,4,3),list(5,6,4))),new int[]{7,0,8}));`

**Follow-up:** How would you handle forward-order digits without reversing inputs?

---


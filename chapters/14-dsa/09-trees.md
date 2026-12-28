# Trees — Java DSA

[Chapter 14](README.md) · [Source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/trees/TreesProblems.java) · [JUnit](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/trees/TreesProblemsTest.java)

All eight solutions are Java 17 code in the linked source. Linked-list and tree helpers define the sample node types.

## Q343. Binary tree maximum depth

**Interview prompt:** Implement Binary tree maximum depth, define input assumptions and justify the trade-offs.

**Brute-force baseline:** BFS level counting O(n) time and O(width) space.

**Optimized implementation:**

```java
public static int maxDepth(Node r) {
    return r==null?0:1+Math.max(maxDepth(r.left),maxDepth(r.right));
}
```

**Dry run and invariant:** Root 3 → levels {3}, {9,20}, {15,7} → depth 3.

**Complexity:** O(n) time, O(height) recursive stack.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(maxDepth(tree()).equals(3));`

**Follow-up:** What happens for a path-shaped tree with 1M nodes?

---

## Q344. Inorder traversal iterative

**Interview prompt:** Implement Inorder traversal iterative, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Recursive inorder traversal O(n) time with stack.

**Optimized implementation:**

```java
public static List<Integer> inorder(Node root) {
    List<Integer> out=new ArrayList<>();
    Deque<Node> stack=new ArrayDeque<>();
    Node cur=root;
    while(cur!=null||!stack.isEmpty()) {
        while(cur!=null) {
            stack.push(cur);
            cur=cur.left;
        }
        cur=stack.pop();
        out.add(cur.val);
        cur=cur.right;
    }
    return out;
}
```

**Dry run and invariant:** Push left path to 9, visit 9 then 3 then right subtree.

**Complexity:** O(n) time, O(height) stack plus output.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(inorder(tree()).equals(List.of(9,3,15,20,7)));`

**Follow-up:** How does Morris traversal attain O(1) auxiliary space?

---

## Q345. Binary tree level order

**Interview prompt:** Implement Binary tree level order, define input assumptions and justify the trade-offs.

**Brute-force baseline:** DFS with depth-indexed lists O(n) time.

**Optimized implementation:**

```java
public static List<List<Integer>> levels(Node root) {
    if(root==null)return List.of();
    List<List<Integer>> out=new ArrayList<>();
    Queue<Node> q=new ArrayDeque<>();
    q.add(root);
    while(!q.isEmpty()) {
        int n=q.size();
        List<Integer> level=new ArrayList<>();
        for(int i=0;i<n;i++) {
            Node x=q.remove();
            level.add(x.val);
            if(x.left!=null)q.add(x.left);
            if(x.right!=null)q.add(x.right);
        }
        out.add(level);
    }
    return out;
}
```

**Dry run and invariant:** Queue 3, then 9/20, then 15/7, process per level length.

**Complexity:** O(n) time, O(width) queue plus output.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(levels(tree()).equals(List.of(List.of(3),List.of(9,20),List.of(15,7))));`

**Follow-up:** What is zigzag level order?

---

## Q346. Validate BST range

**Interview prompt:** Implement Validate BST range, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Check local parent/child comparisons only (incorrect for deep violations).

**Optimized implementation:**

```java
public static boolean validBst(Node root) {
    return check(root,Long.MIN_VALUE,Long.MAX_VALUE);
}
private static boolean check(Node r,long low,long high) {
    return r==null||((long)r.val>low&&r.val<high&&check(r.left,low,r.val)&&check(r.right,r.val,high));
}
```

**Dry run and invariant:** Every left descendant must be below all ancestor upper bounds.

**Complexity:** O(n) time, O(height) stack.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(validBst(bst()) && !validBst(tree()));`

**Follow-up:** What duplicate-key policy is assumed?

---

## Q347. Lowest common ancestor BST

**Interview prompt:** Implement Lowest common ancestor BST, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Find two root-to-node paths and compare O(height) memory.

**Optimized implementation:**

```java
public static Node lcaBst(Node root,int a,int b) {
    while(root!=null) {
        if(a<root.val&&b<root.val)root=root.left;
        else if(a>root.val&&b>root.val)root=root.right;
        else return root;
    }
    return null;
}
```

**Dry run and invariant:** 2 and 8 fall on opposite sides of BST root 6 → LCA 6.

**Complexity:** O(height) time, O(1) space, assumes both values present.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(lcaBst(bst(),2,8).val==6);`

**Follow-up:** How does LCA differ in a general binary tree?

---

## Q348. Diameter of binary tree

**Interview prompt:** Implement Diameter of binary tree, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Compute depth separately for every subtree O(n²) worst case.

**Optimized implementation:**

```java
public static int diameter(Node root) {
    int[] best= {
        0
    };
    height(root,best);
    return best[0];
}
private static int height(Node r,int[] best) {
    if(r==null)return 0;
    int a=height(r.left,best),b=height(r.right,best);
    best[0]=Math.max(best[0],a+b);
    return 1+Math.max(a,b);
}
```

**Dry run and invariant:** For sample tree path 9→3→20→15 has three edges.

**Complexity:** O(n) time, O(height) stack.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(diameter(tree())==3);`

**Follow-up:** Is diameter counted by nodes or edges?

---

## Q349. Invert binary tree

**Interview prompt:** Implement Invert binary tree, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Copy into new mirrored tree O(n) space.

**Optimized implementation:**

```java
public static Node invert(Node r) {
    if(r==null)return null;
    Node t=r.left;
    r.left=invert(r.right);
    r.right=invert(t);
    return r;
}
```

**Dry run and invariant:** Swap left and right at each node recursively.

**Complexity:** O(n) time, O(height) stack, mutates tree.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(invertedCheck());`

**Follow-up:** What if the tree is shared/immutable?

---

## Q350. Path sum root-to-leaf

**Interview prompt:** Implement Path sum root-to-leaf, define input assumptions and justify the trade-offs.

**Brute-force baseline:** Enumerate root-to-leaf paths and sum each O(n*height).

**Optimized implementation:**

```java
public static boolean pathSum(Node r,int sum) {
    if(r==null)return false;
    if(r.left==null&&r.right==null)return sum==r.val;
    return pathSum(r.left,sum-r.val)||pathSum(r.right,sum-r.val);
}
```

**Dry run and invariant:** 3→20→7 sums 30, so true.

**Complexity:** O(n) time, O(height) stack.

**Edge cases and common mistakes:** Test empty/null (according to API contract), missing target, duplicates, skewed input and mutation. Never silently use value equality when node identity is required.

**JUnit test:** `assertTrue(pathSum(tree(),30) && !pathSum(tree(),100));`

**Follow-up:** How would you return all matching root-to-leaf paths?

---


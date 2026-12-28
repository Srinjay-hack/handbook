package dev.handbook.dsa.trees;
import java.util.*;
/** Eight Java 17 DSA problems. */
public final class TreesProblems{
 private TreesProblems(){}
 public static final class Node {public int val;public Node left,right;public Node(int v){val=v;}}public static Node tree(){Node r=new Node(3);r.left=new Node(9);r.right=new Node(20);r.right.left=new Node(15);r.right.right=new Node(7);return r;}public static Node bst(){Node r=new Node(6);r.left=new Node(2);r.right=new Node(8);return r;}private static boolean invertedCheck(){Node r=tree();invert(r);return r.left.val==20&&r.right.val==9&&r.left.left.val==7;}
// Q343: Binary tree maximum depth
public static int maxDepth(Node r){return r==null?0:1+Math.max(maxDepth(r.left),maxDepth(r.right));}

// Q344: Inorder traversal iterative
public static List<Integer> inorder(Node root){List<Integer> out=new ArrayList<>();Deque<Node> stack=new ArrayDeque<>();Node cur=root;while(cur!=null||!stack.isEmpty()){while(cur!=null){stack.push(cur);cur=cur.left;}cur=stack.pop();out.add(cur.val);cur=cur.right;}return out;}

// Q345: Binary tree level order
public static List<List<Integer>> levels(Node root){if(root==null)return List.of();List<List<Integer>> out=new ArrayList<>();Queue<Node> q=new ArrayDeque<>();q.add(root);while(!q.isEmpty()){int n=q.size();List<Integer> level=new ArrayList<>();for(int i=0;i<n;i++){Node x=q.remove();level.add(x.val);if(x.left!=null)q.add(x.left);if(x.right!=null)q.add(x.right);}out.add(level);}return out;}

// Q346: Validate BST range
public static boolean validBst(Node root){return check(root,Long.MIN_VALUE,Long.MAX_VALUE);}private static boolean check(Node r,long low,long high){return r==null||((long)r.val>low&&r.val<high&&check(r.left,low,r.val)&&check(r.right,r.val,high));}

// Q347: Lowest common ancestor BST
public static Node lcaBst(Node root,int a,int b){while(root!=null){if(a<root.val&&b<root.val)root=root.left;else if(a>root.val&&b>root.val)root=root.right;else return root;}return null;}

// Q348: Diameter of binary tree
public static int diameter(Node root){int[] best={0};height(root,best);return best[0];}private static int height(Node r,int[] best){if(r==null)return 0;int a=height(r.left,best),b=height(r.right,best);best[0]=Math.max(best[0],a+b);return 1+Math.max(a,b);}

// Q349: Invert binary tree
public static Node invert(Node r){if(r==null)return null;Node t=r.left;r.left=invert(r.right);r.right=invert(t);return r;}

// Q350: Path sum root-to-leaf
public static boolean pathSum(Node r,int sum){if(r==null)return false;if(r.left==null&&r.right==null)return sum==r.val;return pathSum(r.left,sum-r.val)||pathSum(r.right,sum-r.val);}
}

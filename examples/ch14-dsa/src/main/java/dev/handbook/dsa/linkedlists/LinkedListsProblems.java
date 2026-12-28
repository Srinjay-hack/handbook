package dev.handbook.dsa.linkedlists;
import java.util.*;
/** Eight Java 17 DSA problems. */
public final class LinkedListsProblems{
 private LinkedListsProblems(){}
 public static final class Node {public int val;public Node next;public Node(int val){this.val=val;}}public static Node list(int...a){Node d=new Node(0),t=d;for(int x:a){t.next=new Node(x);t=t.next;}return d.next;}public static int[] toArray(Node a){List<Integer> v=new ArrayList<>();for(Node p=a;p!=null;p=p.next)v.add(p.val);return v.stream().mapToInt(Integer::intValue).toArray();}private static boolean cycleCheck(){Node a=list(1,2,3);a.next.next.next=a.next;return hasCycle(a);}private static boolean intersectionCheck(){Node shared=list(8,9);Node a=list(1,2),b=list(5);a.next.next=shared;b.next=shared;return intersection(a,b)==shared;}
// Q335: Reverse singly linked list
public static Node reverse(Node head){Node prev=null;while(head!=null){Node next=head.next;head.next=prev;prev=head;head=next;}return prev;}

// Q336: Detect cycle Floyd
public static boolean hasCycle(Node head){Node slow=head,fast=head;while(fast!=null&&fast.next!=null){slow=slow.next;fast=fast.next.next;if(slow==fast)return true;}return false;}

// Q337: Middle node
public static Node middle(Node head){Node slow=head,fast=head;while(fast!=null&&fast.next!=null){slow=slow.next;fast=fast.next.next;}return slow;}

// Q338: Merge two sorted lists
public static Node merge(Node a,Node b){Node dummy=new Node(0),tail=dummy;while(a!=null&&b!=null){if(a.val<=b.val){tail.next=a;a=a.next;}else{tail.next=b;b=b.next;}tail=tail.next;}tail.next=a!=null?a:b;return dummy.next;}

// Q339: Remove nth node from end
public static Node removeNth(Node head,int n){if(n<1)throw new IllegalArgumentException();Node dummy=new Node(0);dummy.next=head;Node fast=dummy,slow=dummy;for(int i=0;i<n;i++){fast=fast.next;if(fast==null)throw new IllegalArgumentException();}while(fast.next!=null){fast=fast.next;slow=slow.next;}slow.next=slow.next.next;return dummy.next;}

// Q340: Palindrome linked list
public static boolean palindrome(Node head){List<Integer> a=new ArrayList<>();for(Node p=head;p!=null;p=p.next)a.add(p.val);for(int l=0,r=a.size()-1;l<r;l++,r--)if(!a.get(l).equals(a.get(r)))return false;return true;}

// Q341: Intersection of linked lists
public static Node intersection(Node a,Node b){Node p=a,q=b;while(p!=q){p=p==null?b:p.next;q=q==null?a:q.next;}return p;}

// Q342: Add two numbers reversed digits
public static Node addNumbers(Node a,Node b){Node dummy=new Node(0),t=dummy;int carry=0;while(a!=null||b!=null||carry!=0){int sum=carry+(a==null?0:a.val)+(b==null?0:b.val);t.next=new Node(sum%10);t=t.next;carry=sum/10;if(a!=null)a=a.next;if(b!=null)b=b.next;}return dummy.next;}
}

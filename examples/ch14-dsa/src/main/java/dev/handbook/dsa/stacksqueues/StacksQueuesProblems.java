package dev.handbook.dsa.stacksqueues;
import java.util.*;
/** Eight Java 17 DSA problems. */
public final class StacksQueuesProblems{
 private StacksQueuesProblems(){}
 private static boolean minStackCheck(){MinStack s=new MinStack();s.push(3);s.push(1);s.push(2);boolean ok=s.min()==1&&s.pop()==2&&s.min()==1;return ok&&s.pop()==1&&s.min()==3;}private static boolean queueCheck(){TwoStackQueue q=new TwoStackQueue();q.offer(1);q.offer(2);q.offer(3);return q.poll()==1&&q.poll()==2&&q.poll()==3&&q.isEmpty();}
// Q327: Valid parentheses
public static boolean validBrackets(String s){Deque<Character> d=new ArrayDeque<>();for(char c:s.toCharArray()){if(c=='('||c=='['||c=='{')d.push(c);else if(c==')'||c==']'||c=='}'){if(d.isEmpty())return false;char x=d.pop();if(c==')'&&x!='('||c==']'&&x!='['||c=='}'&&x!='{')return false;}else return false;}return d.isEmpty();}

// Q328: Next greater element to right
public static int[] nextGreater(int[] a){int[] out=new int[a.length];Arrays.fill(out,-1);Deque<Integer> stack=new ArrayDeque<>();for(int i=0;i<a.length;i++){while(!stack.isEmpty()&&a[i]>a[stack.peek()])out[stack.pop()]=a[i];stack.push(i);}return out;}

// Q329: Daily temperatures
public static int[] dailyTemperatures(int[] t){int[] out=new int[t.length];Deque<Integer> stack=new ArrayDeque<>();for(int i=0;i<t.length;i++){while(!stack.isEmpty()&&t[i]>t[stack.peek()]){int j=stack.pop();out[j]=i-j;}stack.push(i);}return out;}

// Q330: Evaluate reverse Polish notation
public static int evalRpn(String[] tokens){Deque<Integer> stack=new ArrayDeque<>();for(String t:tokens){if(t.equals("+")||t.equals("-")||t.equals("*")||t.equals("/")){int b=stack.pop(),a=stack.pop();stack.push(switch(t){case "+"->a+b;case "-"->a-b;case "*"->a*b;default->a/b;});}else stack.push(Integer.parseInt(t));}if(stack.size()!=1)throw new IllegalArgumentException();return stack.pop();}

// Q331: Largest rectangle histogram
public static long largestRectangle(int[] h){Deque<Integer> st=new ArrayDeque<>();long best=0;for(int i=0;i<=h.length;i++){int value=i==h.length?0:h[i];while(!st.isEmpty()&&value<h[st.peek()]){int idx=st.pop(),left=st.isEmpty()?0:st.peek()+1;best=Math.max(best,(long)h[idx]*(i-left));}st.push(i);}return best;}

// Q332: Min stack
public static final class MinStack {private final Deque<Integer> stack=new ArrayDeque<>(),mins=new ArrayDeque<>();public void push(int v){stack.push(v);mins.push(mins.isEmpty()?v:Math.min(v,mins.peek()));}public int pop(){mins.pop();return stack.pop();}public int min(){return mins.peek();}}

// Q333: Queue using two stacks
public static final class TwoStackQueue {private final Deque<Integer> in=new ArrayDeque<>(),out=new ArrayDeque<>();public void offer(int v){in.push(v);}public int poll(){if(out.isEmpty())while(!in.isEmpty())out.push(in.pop());return out.pop();}public boolean isEmpty(){return in.isEmpty()&&out.isEmpty();}}

// Q334: Sliding window maximum
public static int[] windowMax(int[] a,int k){if(k<1||k>a.length)throw new IllegalArgumentException();int[] out=new int[a.length-k+1];Deque<Integer> dq=new ArrayDeque<>();for(int i=0;i<a.length;i++){while(!dq.isEmpty()&&dq.peekFirst()<=i-k)dq.pollFirst();while(!dq.isEmpty()&&a[dq.peekLast()]<=a[i])dq.pollLast();dq.addLast(i);if(i>=k-1)out[i-k+1]=a[dq.peekFirst()];}return out;}
}

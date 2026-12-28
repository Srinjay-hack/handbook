package dev.handbook.dsa.greedybacktracking;
import java.util.*;
import java.util.stream.*;
/** Java 17 DSA algorithm patterns; eight distinct exercises. */
public final class GreedyBacktrackingProblems {
private GreedyBacktrackingProblems(){}
// Q383: Jump game reachability
public static boolean canJump(int[] a){int far=0;for(int i=0;i<a.length;i++){if(i>far)return false;far=Math.max(far,i+a[i]);}return true;}

// Q384: Minimum jumps
public static int minJumps(int[] a){if(a.length<=1)return 0;int jumps=0,end=0,far=0;for(int i=0;i<a.length-1;i++){if(i>far)return -1;far=Math.max(far,i+a[i]);if(i==end){if(far==end)return -1;jumps++;end=far;}}return end>=a.length-1?jumps:-1;}

// Q385: Non-overlapping intervals deletions
public static int eraseOverlap(int[][] in){int[][] a=in.clone();Arrays.sort(a,Comparator.comparingInt(x->x[1]));int end=Integer.MIN_VALUE,count=0;for(int[] x:a){if(x[0]>=end)end=x[1];else count++;}return count;}

// Q386: Merge overlapping intervals
public static int[][] mergeIntervals(int[][] intervals){if(intervals.length==0)return new int[0][];int[][] a=Arrays.stream(intervals).map(int[]::clone).toArray(int[][]::new);Arrays.sort(a,Comparator.comparingInt(x->x[0]));List<int[]> out=new ArrayList<>();int[] cur=a[0];for(int i=1;i<a.length;i++){if(a[i][0]<=cur[1])cur[1]=Math.max(cur[1],a[i][1]);else{out.add(cur);cur=a[i];}}out.add(cur);return out.toArray(new int[0][]);}

// Q387: Subsets power set
public static List<List<Integer>> subsets(int[] a){List<List<Integer>> out=new ArrayList<>();out.add(List.of());for(int x:a){int size=out.size();for(int i=0;i<size;i++){List<Integer> next=new ArrayList<>(out.get(i));next.add(x);out.add(next);}}return out;}

// Q388: Generate balanced parentheses
public static List<String> parentheses(int n){if(n<0)throw new IllegalArgumentException();List<String> out=new ArrayList<>();gen(n,0,0,new StringBuilder(),out);return out;}private static void gen(int n,int open,int close,StringBuilder s,List<String> out){if(s.length()==2*n){out.add(s.toString());return;}if(open<n){s.append('(');gen(n,open+1,close,s,out);s.deleteCharAt(s.length()-1);}if(close<open){s.append(')');gen(n,open,close+1,s,out);s.deleteCharAt(s.length()-1);}}

// Q389: Permutations of distinct values
public static List<List<Integer>> permutations(int[] a){List<List<Integer>> out=new ArrayList<>();perm(a,new boolean[a.length],new ArrayList<>(),out);return out;}private static void perm(int[] a,boolean[] used,List<Integer> cur,List<List<Integer>> out){if(cur.size()==a.length){out.add(new ArrayList<>(cur));return;}for(int i=0;i<a.length;i++)if(!used[i]){used[i]=true;cur.add(a[i]);perm(a,used,cur,out);cur.remove(cur.size()-1);used[i]=false;}}

// Q390: Combination sum reusable choices
public static List<List<Integer>> combinationSum(int[] nums,int target){if(target<0)throw new IllegalArgumentException();int[] a=Arrays.stream(nums).distinct().sorted().toArray();for(int x:a)if(x<=0)throw new IllegalArgumentException();List<List<Integer>> out=new ArrayList<>();comb(a,0,target,new ArrayList<>(),out);return out;}private static void comb(int[] a,int start,int left,List<Integer> cur,List<List<Integer>> out){if(left==0){out.add(new ArrayList<>(cur));return;}for(int i=start;i<a.length&&a[i]<=left;i++){cur.add(a[i]);comb(a,i,left-a[i],cur,out);cur.remove(cur.size()-1);}}
}

package dev.handbook.dsa.slidingwindow;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 algorithms. */
public final class SlidingWindowProblems{
private SlidingWindowProblems(){}
// Q303: Maximum sum fixed window
public static long maxFixedWindow(int[] a,int k){if(k<1||k>a.length)throw new IllegalArgumentException();long sum=0;for(int i=0;i<k;i++)sum+=a[i];long best=sum;for(int i=k;i<a.length;i++){sum+=a[i]-a[i-k];best=Math.max(best,sum);}return best;}

// Q304: Minimum length sum at least target
public static int minLengthAtLeast(int target,int[] a){if(target<=0)throw new IllegalArgumentException();int left=0,best=Integer.MAX_VALUE;long sum=0;for(int right=0;right<a.length;right++){if(a[right]<=0)throw new IllegalArgumentException("requires positives");sum+=a[right];while(sum>=target){best=Math.min(best,right-left+1);sum-=a[left++];}}return best==Integer.MAX_VALUE?0:best;}

// Q305: Longest at most K distinct
public static int atMostKDistinct(String s,int k){if(k<=0)return 0;int[] a=s.codePoints().toArray();Map<Integer,Integer> f=new HashMap<>();int left=0,best=0;for(int right=0;right<a.length;right++){f.merge(a[right],1,Integer::sum);while(f.size()>k){int v=a[left++];int n=f.get(v)-1;if(n==0)f.remove(v);else f.put(v,n);}best=Math.max(best,right-left+1);}return best;}

// Q306: Minimum window containing characters
public static String minimumWindow(String s,String t){if(t.isEmpty())return "";Map<Character,Integer> need=new HashMap<>();for(char c:t.toCharArray())need.merge(c,1,Integer::sum);int missing=t.length(),left=0,best=Integer.MAX_VALUE,start=0;for(int right=0;right<s.length();right++){char c=s.charAt(right);int old=need.getOrDefault(c,0);if(old>0)missing--;need.put(c,old-1);while(missing==0){if(right-left+1<best){best=right-left+1;start=left;}char pop=s.charAt(left++);int n=need.getOrDefault(pop,0)+1;need.put(pop,n);if(n>0)missing++;}}return best==Integer.MAX_VALUE?"":s.substring(start,start+best);}

// Q307: Longest ones after K flips
public static int longestOnes(int[] a,int k){if(k<0)throw new IllegalArgumentException();int left=0,zeros=0,best=0;for(int right=0;right<a.length;right++){if(a[right]==0)zeros++;else if(a[right]!=1)throw new IllegalArgumentException("binary input");while(zeros>k)if(a[left++]==0)zeros--;best=Math.max(best,right-left+1);}return best;}

// Q308: Find anagram start indices
public static List<Integer> anagramIndices(String s,String p){if(p.isEmpty()||p.length()>s.length())return List.of();int[] want=new int[65536],have=new int[65536];for(char c:p.toCharArray())want[c]++;List<Integer> res=new ArrayList<>();for(int i=0;i<s.length();i++){have[s.charAt(i)]++;if(i>=p.length())have[s.charAt(i-p.length())]--;if(i+1>=p.length()&&Arrays.equals(have,want))res.add(i+1-p.length());}return res;}

// Q309: Maximum consecutive fruits
public static int fruitBaskets(int[] a){Map<Integer,Integer> f=new HashMap<>();int left=0,best=0;for(int right=0;right<a.length;right++){f.merge(a[right],1,Integer::sum);while(f.size()>2){int x=a[left++],n=f.get(x)-1;if(n==0)f.remove(x);else f.put(x,n);}best=Math.max(best,right-left+1);}return best;}

// Q310: Longest repeating char replacement
public static int repeatingReplacement(String s,int k){if(k<0)throw new IllegalArgumentException();int[] f=new int[26];int left=0,max=0,best=0;for(int right=0;right<s.length();right++){char c=s.charAt(right);if(c<'A'||c>'Z')throw new IllegalArgumentException("uppercase A-Z only");max=Math.max(max,++f[c-'A']);while(right-left+1-max>k)f[s.charAt(left++)-'A']--;best=Math.max(best,right-left+1);}return best;}
}

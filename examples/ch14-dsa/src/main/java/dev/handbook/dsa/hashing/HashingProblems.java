package dev.handbook.dsa.hashing;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 hashing interview algorithms. */
public final class HashingProblems {
 private HashingProblems(){}
 // Q295: Two sum indices
 public static int[] twoSum(int[] a,int target){Map<Integer,Integer> seen=new HashMap<>();for(int i=0;i<a.length;i++){Integer j=seen.get(target-a[i]);if(j!=null)return new int[]{j,i};seen.putIfAbsent(a[i],i);}return new int[0];}

// Q296: Valid anagram
 public static boolean anagram(String a,String b){int[] x=a.codePoints().toArray(),y=b.codePoints().toArray();if(x.length!=y.length)return false;Map<Integer,Integer> m=new HashMap<>();for(int c:x)m.merge(c,1,Integer::sum);for(int c:y){Integer n=m.get(c);if(n==null)return false;if(n==1)m.remove(c);else m.put(c,n-1);}return m.isEmpty();}

// Q297: Group anagrams
 public static List<List<String>> groupAnagrams(String[] words){Map<String,List<String>> map=new LinkedHashMap<>();for(String w:words){int[] cp=w.codePoints().sorted().toArray();String key=Arrays.toString(cp);map.computeIfAbsent(key,z->new ArrayList<>()).add(w);}return new ArrayList<>(map.values());}

// Q298: Longest consecutive sequence
 public static int longestConsecutive(int[] a){Set<Integer> set=new HashSet<>();for(int n:a)set.add(n);int best=0;for(int x:set){if(x!=Integer.MIN_VALUE&&set.contains(x-1))continue;int n=x,len=1;while(n<Integer.MAX_VALUE&&set.contains(n+1)){n++;len++;}best=Math.max(best,len);}return best;}

// Q299: Subarray sum equals K
 public static long countSumK(int[] a,int k){Map<Long,Long> freq=new HashMap<>();freq.put(0L,1L);long prefix=0,ans=0;for(int x:a){prefix+=x;ans+=freq.getOrDefault(prefix-k,0L);freq.merge(prefix,1L,Long::sum);}return ans;}

// Q300: First unique character index
 public static int firstUniqueIndex(String s){int[] a=s.codePoints().toArray();Map<Integer,Integer> count=new HashMap<>();for(int c:a)count.merge(c,1,Integer::sum);for(int i=0;i<a.length;i++)if(count.get(a[i])==1)return i;return -1;}

// Q301: Contains duplicate within K
 public static boolean nearbyDuplicate(int[] a,int k){if(k<0)return false;Map<Integer,Integer> last=new HashMap<>();for(int i=0;i<a.length;i++){Integer old=last.put(a[i],i);if(old!=null&&i-old<=k)return true;}return false;}

// Q302: Set intersection sorted
 public static int[] intersection(int[] a,int[] b){Set<Integer> left=new HashSet<>(),matches=new TreeSet<>();for(int x:a)left.add(x);for(int y:b)if(left.contains(y))matches.add(y);return matches.stream().mapToInt(Integer::intValue).toArray();}
 // Local test helpers intentionally expose only behavior, not infrastructure.
 
}

package dev.handbook.dsa.arrays;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 arrays interview algorithms. */
public final class ArraysProblems {
 private ArraysProblems(){}
 // Q279: Maximum subarray sum
 public static int maxSubarray(int[] a){if(a.length==0)throw new IllegalArgumentException();int best=a[0],cur=0;for(int x:a){cur=Math.max(x,cur+x);best=Math.max(best,cur);}return best;}

// Q280: Product except self
 public static int[] products(int[] a){int n=a.length;int[] out=new int[n];int p=1;for(int i=0;i<n;i++){out[i]=p;p*=a[i];}p=1;for(int i=n-1;i>=0;i--){out[i]*=p;p*=a[i];}return out;}

// Q281: Rotate array right
 public static void rotate(int[] a,int k){if(a.length==0)return;k=Math.floorMod(k,a.length);reverse(a,0,a.length-1);reverse(a,0,k-1);reverse(a,k,a.length-1);}private static void reverse(int[] a,int l,int r){while(l<r){int t=a[l];a[l++]=a[r];a[r--]=t;}}

// Q282: Merge sorted arrays
 public static int[] merge(int[] a,int[] b){int[] c=new int[a.length+b.length];int i=0,j=0,k=0;while(i<a.length&&j<b.length)c[k++]=a[i]<=b[j]?a[i++]:b[j++];while(i<a.length)c[k++]=a[i++];while(j<b.length)c[k++]=b[j++];return c;}

// Q283: Find missing number
 public static int missing(int[] a){int x=a.length;for(int i=0;i<a.length;i++)x^=i^a[i];return x;}

// Q284: Move zeros to end
 public static void moveZeros(int[] a){int w=0;for(int x:a)if(x!=0)a[w++]=x;while(w<a.length)a[w++]=0;}

// Q285: First duplicate value
 public static OptionalInt firstDuplicate(int[] a){Set<Integer> seen=new HashSet<>();for(int v:a)if(!seen.add(v))return OptionalInt.of(v);return OptionalInt.empty();}

// Q286: Majority element
 public static OptionalInt majority(int[] a){int count=0,candidate=0;for(int v:a){if(count==0)candidate=v;count+=v==candidate?1:-1;}if(a.length==0)return OptionalInt.empty();int occurrences=0;for(int v:a)if(v==candidate)occurrences++;return occurrences>a.length/2?OptionalInt.of(candidate):OptionalInt.empty();}
 // Local test helpers intentionally expose only behavior, not infrastructure.
 private static int[] rotateCopy(int[] a,int k){rotate(a,k);return a;} private static int[] moved(int[] a){moveZeros(a);return a;}
}

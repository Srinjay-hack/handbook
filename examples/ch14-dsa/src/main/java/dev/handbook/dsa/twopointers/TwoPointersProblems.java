package dev.handbook.dsa.twopointers;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 algorithms. */
public final class TwoPointersProblems{
private TwoPointersProblems(){}
// Q311: Sorted two sum
public static int[] sortedTwoSum(int[] a,int target){int l=0,r=a.length-1;while(l<r){long sum=(long)a[l]+a[r];if(sum==target)return new int[]{l,r};if(sum<target)l++;else r--;}return new int[0];}

// Q312: Three sum unique triplets
public static List<List<Integer>> threeSum(int[] a){int[] b=a.clone();Arrays.sort(b);List<List<Integer>> out=new ArrayList<>();for(int i=0;i<b.length-2;i++){if(i>0&&b[i]==b[i-1])continue;int l=i+1,r=b.length-1;while(l<r){long sum=(long)b[i]+b[l]+b[r];if(sum==0){out.add(List.of(b[i],b[l],b[r]));int lv=b[l],rv=b[r];while(l<r&&b[l]==lv)l++;while(l<r&&b[r]==rv)r--;}else if(sum<0)l++;else r--;}}return out;}

// Q313: Container with most water
public static long maxWater(int[] h){int l=0,r=h.length-1;long best=0;while(l<r){best=Math.max(best,(long)(r-l)*Math.min(h[l],h[r]));if(h[l]<=h[r])l++;else r--;}return best;}

// Q314: Remove duplicates sorted array
public static int removeDuplicates(int[] a){if(a.length==0)return 0;int w=1;for(int r=1;r<a.length;r++)if(a[r]!=a[w-1])a[w++]=a[r];return w;}

// Q315: Sort colors
public static void sortColors(int[] a){int l=0,i=0,r=a.length-1;while(i<=r){if(a[i]==0){swap(a,l++,i++);}else if(a[i]==1)i++;else if(a[i]==2)swap(a,i,r--);else throw new IllegalArgumentException("0,1,2 only");}}private static void swap(int[] a,int i,int j){int t=a[i];a[i]=a[j];a[j]=t;}

// Q316: Trapping rain water
public static long trappedWater(int[] h){int l=0,r=h.length-1,leftMax=0,rightMax=0;long sum=0;while(l<r){if(h[l]<=h[r]){leftMax=Math.max(leftMax,h[l]);sum+=leftMax-h[l++];}else{rightMax=Math.max(rightMax,h[r]);sum+=rightMax-h[r--];}}return sum;}

// Q317: Valid palindrome after one deletion
public static boolean validOneRemoval(String s){int l=0,r=s.length()-1;while(l<r){if(s.charAt(l)!=s.charAt(r))return palRange(s,l+1,r)||palRange(s,l,r-1);l++;r--;}return true;}private static boolean palRange(String s,int l,int r){while(l<r)if(s.charAt(l++)!=s.charAt(r--))return false;return true;}

// Q318: Squares of sorted array
public static int[] sortedSquares(int[] a){int[] out=new int[a.length];int l=0,r=a.length-1;for(int w=a.length-1;w>=0;w--){long lv=(long)a[l]*a[l],rv=(long)a[r]*a[r];out[w]=(int)Math.max(lv,rv);if(lv>rv)l++;else r--;}return out;}
private static boolean dedupCheck(int[] a){int n=removeDuplicates(a);return n==3&&Arrays.equals(Arrays.copyOf(a,n),new int[]{1,2,3});}
private static boolean sortColorsCheck(int[] a){sortColors(a);return Arrays.equals(a,new int[]{0,0,1,1,2,2});}

}

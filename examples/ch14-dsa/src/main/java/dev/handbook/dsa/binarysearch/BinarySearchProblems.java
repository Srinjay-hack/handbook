package dev.handbook.dsa.binarysearch;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 algorithms. */
public final class BinarySearchProblems{
private BinarySearchProblems(){}
// Q319: Classic binary search
public static int find(int[] a,int x){int l=0,r=a.length-1;while(l<=r){int m=l+(r-l)/2;if(a[m]==x)return m;if(a[m]<x)l=m+1;else r=m-1;}return -1;}

// Q320: Lower bound
public static int lowerBound(int[] a,int x){int l=0,r=a.length;while(l<r){int m=l+(r-l)/2;if(a[m]<x)l=m+1;else r=m;}return l;}

// Q321: First and last occurrence
public static int[] range(int[] a,int target){int l=lowerBound(a,target);if(l==a.length||a[l]!=target)return new int[]{-1,-1};int r=l;int lo=l,hi=a.length;while(lo<hi){int m=lo+(hi-lo)/2;if(a[m]<=target)lo=m+1;else hi=m;}r=lo-1;return new int[]{l,r};}

// Q322: Search rotated sorted array
public static int rotatedIndex(int[] a,int target){int l=0,r=a.length-1;while(l<=r){int m=l+(r-l)/2;if(a[m]==target)return m;if(a[l]<=a[m]){if(a[l]<=target&&target<a[m])r=m-1;else l=m+1;}else{if(a[m]<target&&target<=a[r])l=m+1;else r=m-1;}}return -1;}

// Q323: Minimum rotated array
public static int rotatedMin(int[] a){if(a.length==0)throw new IllegalArgumentException();int l=0,r=a.length-1;while(l<r){int m=l+(r-l)/2;if(a[m]>a[r])l=m+1;else r=m;}return a[l];}

// Q324: Integer square root
public static int sqrtFloor(int x){if(x<0)throw new IllegalArgumentException();int l=0,r=Math.min(x,46340);while(l<=r){int m=l+(r-l)/2;long sq=(long)m*m;if(sq<=x)l=m+1;else r=m-1;}return r;}

// Q325: Peak element index
public static int peak(int[] a){if(a.length==0)throw new IllegalArgumentException();int l=0,r=a.length-1;while(l<r){int m=l+(r-l)/2;if(a[m]<a[m+1])l=m+1;else r=m;}return l;}

// Q326: Ship packages within D days
public static int shipCapacity(int[] weights,int days){if(days<=0||weights.length==0)throw new IllegalArgumentException();long low=0,high=0;for(int w:weights){if(w<0)throw new IllegalArgumentException();low=Math.max(low,w);high+=w;}while(low<high){long mid=low+(high-low)/2;int used=1;long load=0;for(int w:weights){if(load+w>mid){used++;load=0;}load+=w;}if(used<=days)high=mid;else low=mid+1;}return Math.toIntExact(low);}
}

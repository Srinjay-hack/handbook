package dev.handbook.dsa.dp;
import java.util.*;
import java.util.stream.*;
/** Java 17 DSA algorithm patterns; eight distinct exercises. */
public final class DynamicProgrammingProblems {
private DynamicProgrammingProblems(){}
// Q375: Climbing stairs
public static long stairs(int n){if(n<0)throw new IllegalArgumentException();if(n<=1)return 1;long a=1,b=1;for(int i=2;i<=n;i++){long c=Math.addExact(a,b);a=b;b=c;}return b;}

// Q376: House robber
public static long rob(int[] a){long prev2=0,prev1=0;for(int x:a){long next=Math.max(prev1,prev2+x);prev2=prev1;prev1=next;}return prev1;}

// Q377: Coin change min coins
public static int minCoins(int[] coins,int amount){if(amount<0)throw new IllegalArgumentException();int[] dp=new int[amount+1];Arrays.fill(dp,amount+1);dp[0]=0;for(int v=1;v<=amount;v++)for(int coin:coins){if(coin<=0)throw new IllegalArgumentException();if(coin<=v)dp[v]=Math.min(dp[v],dp[v-coin]+1);}return dp[amount]>amount?-1:dp[amount];}

// Q378: Longest increasing subsequence
public static int lis(int[] a){int[] tails=new int[a.length];int size=0;for(int x:a){int l=0,r=size;while(l<r){int m=l+(r-l)/2;if(tails[m]<x)l=m+1;else r=m;}tails[l]=x;if(l==size)size++;}return size;}

// Q379: Longest common subsequence
public static int lcs(String a,String b){int[] prev=new int[b.length()+1];for(int i=1;i<=a.length();i++){int[] cur=new int[b.length()+1];for(int j=1;j<=b.length();j++)cur[j]=a.charAt(i-1)==b.charAt(j-1)?prev[j-1]+1:Math.max(prev[j],cur[j-1]);prev=cur;}return prev[b.length()];}

// Q380: Unique paths grid
public static long uniquePaths(int rows,int cols){if(rows<1||cols<1)return 0;long[] dp=new long[cols];Arrays.fill(dp,1);for(int r=1;r<rows;r++)for(int c=1;c<cols;c++)dp[c]=Math.addExact(dp[c],dp[c-1]);return dp[cols-1];}

// Q381: 0/1 knapsack value
public static int knapsack(int[] weights,int[] values,int capacity){if(weights.length!=values.length||capacity<0)throw new IllegalArgumentException();int[] dp=new int[capacity+1];for(int i=0;i<weights.length;i++){int w=weights[i],v=values[i];if(w<0)throw new IllegalArgumentException();for(int c=capacity;c>=w;c--)dp[c]=Math.max(dp[c],dp[c-w]+v);}return dp[capacity];}

// Q382: Edit distance
public static int editDistance(String a,String b){int[] prev=new int[b.length()+1];for(int j=0;j<=b.length();j++)prev[j]=j;for(int i=1;i<=a.length();i++){int[] cur=new int[b.length()+1];cur[0]=i;for(int j=1;j<=b.length();j++)cur[j]=a.charAt(i-1)==b.charAt(j-1)?prev[j-1]:1+Math.min(prev[j-1],Math.min(prev[j],cur[j-1]));prev=cur;}return prev[b.length()];}
}

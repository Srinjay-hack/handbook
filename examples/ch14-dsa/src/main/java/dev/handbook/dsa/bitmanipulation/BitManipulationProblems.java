package dev.handbook.dsa.bitmanipulation;
import java.util.*;
import java.util.stream.*;
/** Java 17 DSA algorithm patterns; eight distinct exercises. */
public final class BitManipulationProblems {
private BitManipulationProblems(){}
// Q391: Single number among pairs
public static int single(int[] a){int x=0;for(int n:a)x^=n;return x;}

// Q392: Count set bits
public static int setBits(int x){int count=0;while(x!=0){x&=x-1;count++;}return count;}

// Q393: Is power of two
public static boolean powerOfTwo(int n){return n>0&&(n&(n-1))==0;}

// Q394: Missing number via XOR
public static int missingXor(int[] a){int x=a.length;for(int i=0;i<a.length;i++)x^=i^a[i];return x;}

// Q395: Reverse 32 bits
public static int reverseBits(int n){int out=0;for(int i=0;i<32;i++){out=(out<<1)|(n&1);n>>>=1;}return out;}

// Q396: Hamming distance
public static int hamming(int x,int y){return Integer.bitCount(x^y);}

// Q397: Subset masks
public static List<Integer> masks(int n){if(n<0||n>20)throw new IllegalArgumentException();List<Integer> out=new ArrayList<>();for(int mask=0;mask<(1<<n);mask++)out.add(mask);return out;}

// Q398: Sum without plus
public static int add(int a,int b){while(b!=0){int carry=(a&b)<<1;a=a^b;b=carry;}return a;}
}

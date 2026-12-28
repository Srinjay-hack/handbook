package dev.handbook.dsa.strings;
import java.util.*;
import java.util.stream.*;
/** Eight focused Java 17 strings interview algorithms. */
public final class StringsProblems {
 private StringsProblems(){}
 // Q287: Reverse string by code points
 public static String reverseCodePoints(String s){int[] a=s.codePoints().toArray();StringBuilder b=new StringBuilder();for(int i=a.length-1;i>=0;i--)b.appendCodePoint(a[i]);return b.toString();}

// Q288: Valid palindrome ignoring punctuation
 public static boolean palindrome(String s){int l=0,r=s.length()-1;while(l<r){int a=s.codePointAt(l),b=s.codePointBefore(r+1);if(!Character.isLetterOrDigit(a)){l+=Character.charCount(a);continue;}if(!Character.isLetterOrDigit(b)){r-=Character.charCount(b);continue;}if(Character.toLowerCase(a)!=Character.toLowerCase(b))return false;l+=Character.charCount(a);r-=Character.charCount(b);}return true;}

// Q289: Longest common prefix
 public static String prefix(String[] a){if(a.length==0)return "";String p=a[0];for(int i=1;i<a.length;i++){while(!a[i].startsWith(p))p=p.substring(0,p.length()-1);}return p;}

// Q290: String compression
 public static String compress(String s){StringBuilder b=new StringBuilder();for(int i=0;i<s.length();){int j=i+1;while(j<s.length()&&s.charAt(j)==s.charAt(i))j++;b.append(s.charAt(i)).append(j-i);i=j;}return b.toString();}

// Q291: Longest substring without repeating characters
 public static int uniqueWindow(String s){Map<Integer,Integer> last=new HashMap<>();int left=0,best=0,i=0;for(int cp:s.codePoints().toArray()){Integer prev=last.put(cp,i);if(prev!=null)left=Math.max(left,prev+1);best=Math.max(best,i-left+1);i++;}return best;}

// Q292: Remove adjacent duplicates
 public static String removeAdjacent(String s){StringBuilder b=new StringBuilder();for(char c:s.toCharArray()){int n=b.length();if(n>0&&b.charAt(n-1)==c)b.deleteCharAt(n-1);else b.append(c);}return b.toString();}

// Q293: Parse integer with overflow detection
 public static OptionalInt parseIntStrict(String s){if(s==null||s.isEmpty())return OptionalInt.empty();int i=0,sign=1;if(s.charAt(0)=='-'||s.charAt(0)=='+'){sign=s.charAt(0)=='-'?-1:1;i++;}if(i==s.length())return OptionalInt.empty();long n=0;for(;i<s.length();i++){char c=s.charAt(i);if(c<'0'||c>'9')return OptionalInt.empty();n=n*10+c-'0';if(n>2147483648L)return OptionalInt.empty();}long v=n*sign;return v<Integer.MIN_VALUE||v>Integer.MAX_VALUE?OptionalInt.empty():OptionalInt.of((int)v);}

// Q294: Check rotation
 public static boolean rotation(String a,String b){return a.length()==b.length()&&(a+a).contains(b);}
 // Local test helpers intentionally expose only behavior, not infrastructure.
 
}

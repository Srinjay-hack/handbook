package dev.handbook.dsa.slidingwindow;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.slidingwindow.SlidingWindowProblems.*;
class SlidingWindowProblemsTest{
@Test void q303(){assertTrue(maxFixedWindow(new int[]{2,1,5,1,3,2},3)==9,"Maximum sum fixed window");}
@Test void q304(){assertTrue(minLengthAtLeast(7,new int[]{2,3,1,2,4,3})==2 && minLengthAtLeast(20,new int[]{1,2,3})==0,"Minimum length sum at least target");}
@Test void q305(){assertTrue(atMostKDistinct("eceba",2)==3 && atMostKDistinct("aa",1)==2,"Longest at most K distinct");}
@Test void q306(){assertTrue(minimumWindow("ADOBECODEBANC","ABC").equals("BANC") && minimumWindow("a","aa").isEmpty(),"Minimum window containing characters");}
@Test void q307(){assertTrue(longestOnes(new int[]{1,1,1,0,0,0,1,1,1,1,0},2)==6,"Longest ones after K flips");}
@Test void q308(){assertTrue(anagramIndices("cbaebabacd","abc").equals(List.of(0,6)),"Find anagram start indices");}
@Test void q309(){assertTrue(fruitBaskets(new int[]{1,2,1,2,3})==4,"Maximum consecutive fruits");}
@Test void q310(){assertTrue(repeatingReplacement("AABABBA",1)==4,"Longest repeating char replacement");}
}

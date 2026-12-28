package dev.handbook.dsa.twopointers;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.twopointers.TwoPointersProblems.*;
class TwoPointersProblemsTest{
@Test void q311(){assertTrue(Arrays.equals(sortedTwoSum(new int[]{2,7,11,15},9),new int[]{0,1}),"Sorted two sum");}
@Test void q312(){assertTrue(threeSum(new int[]{-1,0,1,2,-1,-4}).size()==2 && threeSum(new int[]{0,0,0,0}).equals(List.of(List.of(0,0,0))),"Three sum unique triplets");}
@Test void q313(){assertTrue(maxWater(new int[]{1,8,6,2,5,4,8,3,7})==49,"Container with most water");}
@Test void q314(){assertTrue(dedupCheck(new int[]{1,1,2,2,3}) && removeDuplicates(new int[]{})==0,"Remove duplicates sorted array");}
@Test void q315(){assertTrue(sortColorsCheck(new int[]{2,0,2,1,1,0}),"Sort colors");}
@Test void q316(){assertTrue(trappedWater(new int[]{0,1,0,2,1,0,1,3,2,1,2,1})==6,"Trapping rain water");}
@Test void q317(){assertTrue(validOneRemoval("abca") && !validOneRemoval("abc"),"Valid palindrome after one deletion");}
@Test void q318(){assertTrue(Arrays.equals(sortedSquares(new int[]{-4,-1,0,3,10}),new int[]{0,1,9,16,100}),"Squares of sorted array");}
}

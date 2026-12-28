package dev.handbook.dsa.arrays;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.arrays.ArraysProblems.*;
class ArraysProblemsTest {
 @Test void q279(){assertTrue(maxSubarray(new int[]{-2,1,-3,4,-1,2,1,-5,4})==6 && maxSubarray(new int[]{-5})==-5, "Maximum subarray sum");}
 @Test void q280(){assertTrue(Arrays.equals(products(new int[]{1,2,3,4}),new int[]{24,12,8,6}) && Arrays.equals(products(new int[]{0,2,0}),new int[]{0,0,0}), "Product except self");}
 @Test void q281(){assertTrue(Arrays.equals(rotateCopy(new int[]{1,2,3,4,5},2),new int[]{4,5,1,2,3}) && Arrays.equals(rotateCopy(new int[]{},3),new int[]{}), "Rotate array right");}
 @Test void q282(){assertTrue(Arrays.equals(merge(new int[]{1,3,3},new int[]{2,3,4}),new int[]{1,2,3,3,3,4}), "Merge sorted arrays");}
 @Test void q283(){assertTrue(missing(new int[]{3,0,1})==2 && missing(new int[]{0})==1, "Find missing number");}
 @Test void q284(){assertTrue(Arrays.equals(moved(new int[]{0,1,0,3,12}),new int[]{1,3,12,0,0}), "Move zeros to end");}
 @Test void q285(){assertTrue(firstDuplicate(new int[]{2,1,3,1,2}).orElse(-1)==1 && firstDuplicate(new int[]{1,2}).isEmpty(), "First duplicate value");}
 @Test void q286(){assertTrue(majority(new int[]{2,2,1,2,3}).orElse(-1)==2 && majority(new int[]{1,2,3}).isEmpty(), "Majority element");}
}

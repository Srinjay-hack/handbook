package dev.handbook.dsa.binarysearch;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.binarysearch.BinarySearchProblems.*;
class BinarySearchProblemsTest{
@Test void q319(){assertTrue(find(new int[]{1,3,5,7},5)==2 && find(new int[]{1,3,5},4)==-1,"Classic binary search");}
@Test void q320(){assertTrue(lowerBound(new int[]{1,2,2,4},2)==1 && lowerBound(new int[]{1,2},9)==2,"Lower bound");}
@Test void q321(){assertTrue(Arrays.equals(range(new int[]{5,7,7,8,8,10},8),new int[]{3,4}),"First and last occurrence");}
@Test void q322(){assertTrue(rotatedIndex(new int[]{4,5,6,7,0,1,2},0)==4,"Search rotated sorted array");}
@Test void q323(){assertTrue(rotatedMin(new int[]{3,4,5,1,2})==1,"Minimum rotated array");}
@Test void q324(){assertTrue(sqrtFloor(8)==2 && sqrtFloor(Integer.MAX_VALUE)==46340,"Integer square root");}
@Test void q325(){assertTrue(peak(new int[]{1,2,3,1})==2,"Peak element index");}
@Test void q326(){assertTrue(shipCapacity(new int[]{1,2,3,1,1},4)==3,"Ship packages within D days");}
}

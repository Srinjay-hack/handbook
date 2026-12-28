package dev.handbook.dsa.bitmanipulation;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.bitmanipulation.BitManipulationProblems.*;
class BitManipulationProblemsTest{
@Test void q391(){assertTrue(single(new int[]{4,1,2,1,2})==4,"Single number among pairs");}
@Test void q392(){assertTrue(setBits(11)==3 && setBits(-1)==32,"Count set bits");}
@Test void q393(){assertTrue(powerOfTwo(16) && !powerOfTwo(0) && !powerOfTwo(12),"Is power of two");}
@Test void q394(){assertTrue(missingXor(new int[]{3,0,1})==2,"Missing number via XOR");}
@Test void q395(){assertTrue(reverseBits(1)==Integer.MIN_VALUE,"Reverse 32 bits");}
@Test void q396(){assertTrue(hamming(1,4)==2 && hamming(7,7)==0,"Hamming distance");}
@Test void q397(){assertTrue(masks(3).equals(List.of(0,1,2,3,4,5,6,7)),"Subset masks");}
@Test void q398(){assertTrue(add(5,7)==12 && add(-2,1)==-1,"Sum without plus");}
}

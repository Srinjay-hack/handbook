package dev.handbook.dsa.dp;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.dp.DynamicProgrammingProblems.*;
class DynamicProgrammingProblemsTest{
@Test void q375(){assertTrue(stairs(4)==5 && stairs(0)==1,"Climbing stairs");}
@Test void q376(){assertTrue(rob(new int[]{2,7,9,3,1})==12 && rob(new int[]{})==0,"House robber");}
@Test void q377(){assertTrue(minCoins(new int[]{1,2,5},11)==3 && minCoins(new int[]{2},3)==-1,"Coin change min coins");}
@Test void q378(){assertTrue(lis(new int[]{10,9,2,5,3,7,101,18})==4,"Longest increasing subsequence");}
@Test void q379(){assertTrue(lcs("abcde","ace")==3,"Longest common subsequence");}
@Test void q380(){assertTrue(uniquePaths(3,7)==28 && uniquePaths(1,1)==1,"Unique paths grid");}
@Test void q381(){assertTrue(knapsack(new int[]{1,3,4},new int[]{15,20,30},4)==35,"0/1 knapsack value");}
@Test void q382(){assertTrue(editDistance("horse","ros")==3 && editDistance("","abc")==3,"Edit distance");}
}

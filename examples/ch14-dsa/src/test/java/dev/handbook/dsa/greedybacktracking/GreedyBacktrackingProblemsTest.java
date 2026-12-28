package dev.handbook.dsa.greedybacktracking;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.greedybacktracking.GreedyBacktrackingProblems.*;
class GreedyBacktrackingProblemsTest{
@Test void q383(){assertTrue(canJump(new int[]{2,3,1,1,4}) && !canJump(new int[]{3,2,1,0,4}),"Jump game reachability");}
@Test void q384(){assertTrue(minJumps(new int[]{2,3,1,1,4})==2 && minJumps(new int[]{0,1})==-1,"Minimum jumps");}
@Test void q385(){assertTrue(eraseOverlap(new int[][]{{1,2},{2,3},{3,4},{1,3}})==1,"Non-overlapping intervals deletions");}
@Test void q386(){assertTrue(Arrays.deepEquals(mergeIntervals(new int[][]{{1,3},{2,6},{8,10}}),new int[][]{{1,6},{8,10}}),"Merge overlapping intervals");}
@Test void q387(){assertTrue(subsets(new int[]{1,2}).size()==4 && subsets(new int[]{}).size()==1,"Subsets power set");}
@Test void q388(){assertTrue(parentheses(3).size()==5 && parentheses(0).equals(List.of("")),"Generate balanced parentheses");}
@Test void q389(){assertTrue(permutations(new int[]{1,2,3}).size()==6,"Permutations of distinct values");}
@Test void q390(){assertTrue(combinationSum(new int[]{2,3,6,7},7).size()==2,"Combination sum reusable choices");}
}

package dev.handbook.dsa.hashing;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.hashing.HashingProblems.*;
class HashingProblemsTest {
 @Test void q295(){assertTrue(Arrays.equals(twoSum(new int[]{2,7,11,15},9),new int[]{0,1}), "Two sum indices");}
 @Test void q296(){assertTrue(anagram("listen","silent") && !anagram("rat","car"), "Valid anagram");}
 @Test void q297(){assertTrue(groupAnagrams(new String[]{"eat","tea","tan","ate"}).stream().anyMatch(x->x.size()==3&&x.contains("ate")), "Group anagrams");}
 @Test void q298(){assertTrue(longestConsecutive(new int[]{100,4,200,1,3,2})==4, "Longest consecutive sequence");}
 @Test void q299(){assertTrue(countSumK(new int[]{1,1,1},2)==2 && countSumK(new int[]{0,0},0)==3, "Subarray sum equals K");}
 @Test void q300(){assertTrue(firstUniqueIndex("leetcode")==0 && firstUniqueIndex("aabb")==-1, "First unique character index");}
 @Test void q301(){assertTrue(nearbyDuplicate(new int[]{1,2,3,1},3) && !nearbyDuplicate(new int[]{1,2,3,1},2), "Contains duplicate within K");}
 @Test void q302(){assertTrue(Arrays.equals(intersection(new int[]{4,1,2,2},new int[]{2,2,4}),new int[]{2,4}), "Set intersection sorted");}
}

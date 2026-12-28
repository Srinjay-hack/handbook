package dev.handbook.dsa.strings;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.strings.StringsProblems.*;
class StringsProblemsTest {
 @Test void q287(){assertTrue(reverseCodePoints("A😀B").equals("B😀A"), "Reverse string by code points");}
 @Test void q288(){assertTrue(palindrome("A man, a plan, a canal: Panama") && !palindrome("race a car"), "Valid palindrome ignoring punctuation");}
 @Test void q289(){assertTrue(prefix(new String[]{"flower","flow","flight"}).equals("fl") && prefix(new String[]{}).isEmpty(), "Longest common prefix");}
 @Test void q290(){assertTrue(compress("aaabbc").equals("a3b2c1") && compress("").isEmpty(), "String compression");}
 @Test void q291(){assertTrue(uniqueWindow("abcabcbb")==3 && uniqueWindow("😀a😀")==2, "Longest substring without repeating characters");}
 @Test void q292(){assertTrue(removeAdjacent("abbaca").equals("ca") && removeAdjacent("").isEmpty(), "Remove adjacent duplicates");}
 @Test void q293(){assertTrue(parseIntStrict("-2147483648").orElseThrow()==Integer.MIN_VALUE && parseIntStrict("2147483648").isEmpty(), "Parse integer with overflow detection");}
 @Test void q294(){assertTrue(rotation("waterbottle","erbottlewat") && !rotation("abc","acb"), "Check rotation");}
}

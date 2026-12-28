package dev.handbook.dsa.tries;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static dev.handbook.dsa.tries.TriesProblems.*;
class TriesProblemsTest{
@Test void q359(){assertTrue(trieCheck(),"Insert and search word");}
@Test void q360(){assertTrue(commonPrefix(new String[]{"flower","flow","flight"}).equals("fl"),"Longest common prefix via trie");}
@Test void q361(){assertTrue(wildcardCheck(),"Wildcard dictionary dot matches one");}
@Test void q362(){assertTrue(boardWords(new char[][]{{'o','a'},{'e','t'}},new String[]{"oa","at","zz"}).equals(List.of("oa","at")),"Find words on board");}
@Test void q363(){assertTrue(replaceRoots(Set.of("cat","bat","rat"),"the cattle was rattled").equals("the cat was rat"),"Replace words by shortest root");}
@Test void q364(){assertTrue(suggestions(List.of("app","apple","ape","banana"),"ap",2).equals(List.of("ape","app")),"Autocomplete prefix suggestions");}
@Test void q365(){assertTrue(distinctSubstrings("aba")==5,"Count distinct substrings");}
@Test void q366(){assertTrue(allPrefixesWord(new String[]{"w","wo","wor","worl","world","a","ap"}).equals("world"),"Longest word with all prefixes");}
}

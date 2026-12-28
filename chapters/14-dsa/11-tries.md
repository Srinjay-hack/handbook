# Tries — Java DSA Problems

[Chapter 14](README.md) · [Runnable Java 17 source](../../examples/ch14-dsa/src/main/java/dev/handbook/dsa/tries/TriesProblems.java) · [JUnit tests](../../examples/ch14-dsa/src/test/java/dev/handbook/dsa/tries/TriesProblemsTest.java)

**Caveat:** Several trie prompts intentionally present baseline implementations and discuss trie optimizations as interview follow-ups. Complexity is for the **actual Java method shown**, not a hypothetical faster implementation. The graphs chapter uses BFS, DFS, Dijkstra and DSU; edge data is assumed well formed.

## Q359. Insert and search word

**Problem:** Implement Insert and search word, documenting data constraints and output conventions.

**Brute-force alternative:** Linear scan of all words O(total characters) per query.

**Runnable Java 17 method:**

```java
public static final class Trie {
    private final T root=new T();
    private static final class T {
        Map<Character,T> next=new HashMap<>();
        boolean terminal;
    }
    public void insert(String s) {
        T n=root;
        for(char c:s.toCharArray())n=n.next.computeIfAbsent(c,k->new T());
        n.terminal=true;
    }
    public boolean search(String s) {
        T n=node(s);
        return n!=null&&n.terminal;
    }
    public boolean startsWith(String s) {
        return node(s)!=null;
    }
    private T node(String s) {
        T n=root;
        for(char c:s.toCharArray()) {
            n=n.next.get(c);
            if(n==null)return null;
        }
        return n;
    }
}
```

**Explanation / dry run:** Insert apple creates a→p→p→l→e; search apple succeeds, app not terminal.

**Complexity of this implementation:** O(length) insertion/query, O(total stored chars) space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(trieCheck());`

**Interview follow-up:** Why does prefix existence differ from whole-word existence?

---

## Q360. Longest common prefix via trie

**Problem:** Implement Longest common prefix via trie, documenting data constraints and output conventions.

**Brute-force alternative:** Compare every candidate prefix to each word O(total length of comparisons).

**Runnable Java 17 method:**

```java
public static String commonPrefix(String[] words) {
    if(words.length==0)return "";
    Trie t=new Trie();
    for(String w:words)t.insert(w);
    StringBuilder b=new StringBuilder();
    String first=words[0];
    for(int i=1;i<=first.length();i++) {
        String p=first.substring(0,i);
        for(String w:words)if(!w.startsWith(p))return b.toString();
        b.append(first.charAt(i-1));
    }
    return b.toString();
}
```

**Explanation / dry run:** flower/flow share flo, flight stops at fl.

**Complexity of this implementation:** O(number of comparisons), worst O(m*L²) with substring copies; trie can reduce repeated lookups.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(commonPrefix(new String[]{"flower","flow","flight"}).equals("fl"));`

**Interview follow-up:** Would a trie-node child-count method improve repeated prefix queries?

---

## Q361. Wildcard dictionary dot matches one

**Problem:** Implement Wildcard dictionary dot matches one, documenting data constraints and output conventions.

**Brute-force alternative:** Compare pattern against each stored word O(words*length).

**Runnable Java 17 method:**

```java
public static final class WordDictionary {
    private final W root=new W();
    private static final class W {
        Map<Character,W> child=new HashMap<>();
        boolean end;
    }
    public void add(String s) {
        W n=root;
        for(char c:s.toCharArray())n=n.child.computeIfAbsent(c,k->new W());
        n.end=true;
    }
    public boolean search(String pattern) {
        return match(root,pattern,0);
    }
    private boolean match(W n,String p,int i) {
        if(i==p.length())return n.end;
        char c=p.charAt(i);
        if(c!='.')return n.child.containsKey(c)&&match(n.child.get(c),p,i+1);
        for(W next:n.child.values())if(match(next,p,i+1))return true;
        return false;
    }
}
```

**Explanation / dry run:** Add bad,dad; .ad matches both by branching first char.

**Complexity of this implementation:** O(branches^dots * pattern length) worst-case; trie prunes literal prefixes.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(wildcardCheck());`

**Interview follow-up:** How can repeated wildcard queries be memoized?

---

## Q362. Find words on board

**Problem:** Implement Find words on board, documenting data constraints and output conventions.

**Brute-force alternative:** Search each word independently by DFS (this implementation), then add a shared trie to prune prefixes.

**Runnable Java 17 method:**

```java
public static List<String> boardWords(char[][] b,String[] words) {
    List<String> found=new ArrayList<>();
    for(String w:words)if(exists(b,w))found.add(w);
    return found;
}
private static boolean exists(char[][] b,String w) {
    for(int i=0;i<b.length;i++)for(int j=0;j<b[i].length;j++)if(walk(b,w,0,i,j,new HashSet<>()))return true;
    return false;
}
private static boolean walk(char[][] b,String w,int k,int r,int c,Set<Long> used) {
    if(k==w.length())return true;
    if(r<0||r>=b.length||c<0||c>=b[r].length||b[r][c]!=w.charAt(k))return false;
    long id=((long)r<<32)|(c&0xffffffffL);
    if(!used.add(id))return false;
    boolean ok=walk(b,w,k+1,r+1,c,used)||walk(b,w,k+1,r-1,c,used)||walk(b,w,k+1,r,c+1,used)||walk(b,w,k+1,r,c-1,used);
    used.remove(id);
    return ok;
}
```

**Explanation / dry run:** Board o a / e t: oa along row0, at down column1.

**Complexity of this implementation:** O(W*R*C*4^L) worst-case, O(L) DFS path plus set.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(boardWords(new char[][]{{'o','a'},{'e','t'}},new String[]{"oa","at","zz"}).equals(List.of("oa","at")));`

**Interview follow-up:** How does sharing a trie across words avoid repeated exploration?

---

## Q363. Replace words by shortest root

**Problem:** Implement Replace words by shortest root, documenting data constraints and output conventions.

**Brute-force alternative:** Check all shorter prefixes against list of roots.

**Runnable Java 17 method:**

```java
public static String replaceRoots(Set<String> roots,String sentence) {
    String[] words=sentence.split(" ",-1);
    for(int i=0;i<words.length;i++) {
        String best=words[i];
        for(int j=1;j<=words[i].length();j++)if(roots.contains(words[i].substring(0,j))) {
            best=words[i].substring(0,j);
            break;
        }
        words[i]=best;
    }
    return String.join(" ",words);
}
```

**Explanation / dry run:** cattle → shortest matching root cat; rattled → rat.

**Complexity of this implementation:** O(total characters²) worst-case with substrings; trie traversal O(total characters).

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(replaceRoots(Set.of("cat","bat","rat"),"the cattle was rattled").equals("the cat was rat"));`

**Interview follow-up:** Would a terminal trie node allow early exit?

---

## Q364. Autocomplete prefix suggestions

**Problem:** Implement Autocomplete prefix suggestions, documenting data constraints and output conventions.

**Brute-force alternative:** Scan and sort matching words (reference); trie prefix node is faster for repeated queries.

**Runnable Java 17 method:**

```java
public static List<String> suggestions(List<String> dictionary,String prefix,int k) {
    return dictionary.stream().filter(w->w.startsWith(prefix)).distinct().sorted().limit(k).toList();
}
```

**Explanation / dry run:** Filter prefix ap, sort ape,app,apple; take first two.

**Complexity of this implementation:** O(N*L+M log M) time, O(M) matching words, M matches.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(suggestions(List.of("app","apple","ape","banana"),"ap",2).equals(List.of("ape","app")));`

**Interview follow-up:** How do you rank suggestions by frequency rather than lexicographic order?

---

## Q365. Count distinct substrings

**Problem:** Implement Count distinct substrings, documenting data constraints and output conventions.

**Brute-force alternative:** Enumerate all substrings using Set (baseline); suffix trie or suffix automaton avoids materializing copies.

**Runnable Java 17 method:**

```java
public static int distinctSubstrings(String s) {
    Set<String> seen=new HashSet<>();
    for(int i=0;i<s.length();i++)for(int j=i+1;j<=s.length();j++)seen.add(s.substring(i,j));
    return seen.size();
}
```

**Explanation / dry run:** aba nonempty substrings: a,b,ab,ba,aba → five.

**Complexity of this implementation:** O(n³) worst-case copying/hashing costs, O(n³) stored chars.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(distinctSubstrings("aba")==5);`

**Interview follow-up:** How would a suffix automaton count distinct substrings in O(n)?

---

## Q366. Longest word with all prefixes

**Problem:** Implement Longest word with all prefixes, documenting data constraints and output conventions.

**Brute-force alternative:** Check every prefix in a HashSet; a trie supports faster shared-prefix traversal.

**Runnable Java 17 method:**

```java
public static String allPrefixesWord(String[] words) {
    Set<String> set=new HashSet<>(Arrays.asList(words));
    String best="";
    for(String w:words) {
        boolean valid=true;
        for(int i=1;i<=w.length();i++)if(!set.contains(w.substring(0,i))) {
            valid=false;
            break;
        }
        if(valid&&(w.length()>best.length()||w.length()==best.length()&&w.compareTo(best)<0))best=w;
    }
    return best;
}
```

**Explanation / dry run:** world has w,wo,wor,worl,world all present.

**Complexity of this implementation:** O(total lengths²) with substring copies, O(total input lengths) set space.

**Edge cases and common mistakes:** Check empty inputs, disconnected parts, repeated data, null constraints, overflow and mutable input. For trie-related exercises explicitly distinguish a simple reference implementation from a true trie-optimized approach.

**JUnit verification:** `assertTrue(allPrefixesWord(new String[]{"w","wo","wor","worl","world","a","ap"}).equals("world"));`

**Interview follow-up:** How do you use a trie and DFS ordered lexicographically?

---


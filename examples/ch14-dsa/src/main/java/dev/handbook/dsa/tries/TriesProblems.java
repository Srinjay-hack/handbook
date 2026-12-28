package dev.handbook.dsa.tries;
import java.util.*;
import java.util.stream.*;
/** Java 17 algorithms, 8 numbered exercises. */
public final class TriesProblems{
private TriesProblems(){}
private static boolean trieCheck(){Trie t=new Trie();t.insert("apple");return t.search("apple")&&!t.search("app")&&t.startsWith("app");}private static boolean wildcardCheck(){WordDictionary w=new WordDictionary();w.add("bad");w.add("dad");return w.search(".ad")&&!w.search("pad");}
// Q359: Insert and search word
public static final class Trie {private final T root=new T();private static final class T{Map<Character,T> next=new HashMap<>();boolean terminal;}public void insert(String s){T n=root;for(char c:s.toCharArray())n=n.next.computeIfAbsent(c,k->new T());n.terminal=true;}public boolean search(String s){T n=node(s);return n!=null&&n.terminal;}public boolean startsWith(String s){return node(s)!=null;}private T node(String s){T n=root;for(char c:s.toCharArray()){n=n.next.get(c);if(n==null)return null;}return n;}}

// Q360: Longest common prefix via trie
public static String commonPrefix(String[] words){if(words.length==0)return "";Trie t=new Trie();for(String w:words)t.insert(w);StringBuilder b=new StringBuilder();String first=words[0];for(int i=1;i<=first.length();i++){String p=first.substring(0,i);for(String w:words)if(!w.startsWith(p))return b.toString();b.append(first.charAt(i-1));}return b.toString();}

// Q361: Wildcard dictionary dot matches one
public static final class WordDictionary {private final W root=new W();private static final class W{Map<Character,W> child=new HashMap<>();boolean end;}public void add(String s){W n=root;for(char c:s.toCharArray())n=n.child.computeIfAbsent(c,k->new W());n.end=true;}public boolean search(String pattern){return match(root,pattern,0);}private boolean match(W n,String p,int i){if(i==p.length())return n.end;char c=p.charAt(i);if(c!='.')return n.child.containsKey(c)&&match(n.child.get(c),p,i+1);for(W next:n.child.values())if(match(next,p,i+1))return true;return false;}}

// Q362: Find words on board
public static List<String> boardWords(char[][] b,String[] words){List<String> found=new ArrayList<>();for(String w:words)if(exists(b,w))found.add(w);return found;}private static boolean exists(char[][] b,String w){for(int i=0;i<b.length;i++)for(int j=0;j<b[i].length;j++)if(walk(b,w,0,i,j,new HashSet<>()))return true;return false;}private static boolean walk(char[][] b,String w,int k,int r,int c,Set<Long> used){if(k==w.length())return true;if(r<0||r>=b.length||c<0||c>=b[r].length||b[r][c]!=w.charAt(k))return false;long id=((long)r<<32)|(c&0xffffffffL);if(!used.add(id))return false;boolean ok=walk(b,w,k+1,r+1,c,used)||walk(b,w,k+1,r-1,c,used)||walk(b,w,k+1,r,c+1,used)||walk(b,w,k+1,r,c-1,used);used.remove(id);return ok;}

// Q363: Replace words by shortest root
public static String replaceRoots(Set<String> roots,String sentence){String[] words=sentence.split(" ",-1);for(int i=0;i<words.length;i++){String best=words[i];for(int j=1;j<=words[i].length();j++)if(roots.contains(words[i].substring(0,j))){best=words[i].substring(0,j);break;}words[i]=best;}return String.join(" ",words);}

// Q364: Autocomplete prefix suggestions
public static List<String> suggestions(List<String> dictionary,String prefix,int k){return dictionary.stream().filter(w->w.startsWith(prefix)).distinct().sorted().limit(k).toList();}

// Q365: Count distinct substrings
public static int distinctSubstrings(String s){Set<String> seen=new HashSet<>();for(int i=0;i<s.length();i++)for(int j=i+1;j<=s.length();j++)seen.add(s.substring(i,j));return seen.size();}

// Q366: Longest word with all prefixes
public static String allPrefixesWord(String[] words){Set<String> set=new HashSet<>(Arrays.asList(words));String best="";for(String w:words){boolean valid=true;for(int i=1;i<=w.length();i++)if(!set.contains(w.substring(0,i))){valid=false;break;}if(valid&&(w.length()>best.length()||w.length()==best.length()&&w.compareTo(best)<0))best=w;}return best;}
}

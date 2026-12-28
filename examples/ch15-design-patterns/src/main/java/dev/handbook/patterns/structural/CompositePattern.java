package dev.handbook.patterns.structural;
import java.util.*;
/** File and folder expose the same size() operation. */
public final class CompositePattern{
 private CompositePattern(){}
 public interface Entry {long size();}
 public record FileEntry(long bytes) implements Entry{
  public FileEntry{if(bytes<0)throw new IllegalArgumentException("size");}
  public long size(){return bytes;}
 }
 public static final class Folder implements Entry{
  private final List<Entry> children;
  public Folder(List<? extends Entry> entries){children=List.copyOf(entries);}
  public long size(){long sum=0;for(Entry e:children)sum=Math.addExact(sum,e.size());return sum;}
  public List<Entry> children(){return children;}
 }
}
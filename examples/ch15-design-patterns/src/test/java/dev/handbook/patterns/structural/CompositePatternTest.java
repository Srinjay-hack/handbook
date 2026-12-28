package dev.handbook.patterns.structural;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CompositePatternTest{
 @Test void recursivelyTotalsFilesAndFolders(){
  CompositePattern.Entry nested=new CompositePattern.Folder(List.of(new CompositePattern.FileEntry(10),
   new CompositePattern.Folder(List.of(new CompositePattern.FileEntry(20),new CompositePattern.FileEntry(30)))));
  assertEquals(60,nested.size());
 }
 @Test void cannotMutateChildren(){var f=new CompositePattern.Folder(List.of(new CompositePattern.FileEntry(1)));assertThrows(UnsupportedOperationException.class,()->f.children().clear());}
}
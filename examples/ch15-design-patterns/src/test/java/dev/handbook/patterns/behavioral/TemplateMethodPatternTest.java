package dev.handbook.patterns.behavioral;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TemplateMethodPatternTest{
 @Test void differentParsersShareSameWorkflow(){
  var saved=new ArrayList<String>();
  assertEquals("INV1",new TemplateMethodPattern.CsvImporter(saved).importDocument("INV1,100"));
  assertEquals("INV2",new TemplateMethodPattern.TaggedImporter(saved).importDocument("ID:INV2"));
  assertEquals(List.of("INV1","INV2"),saved);
 }
 @Test void validationPreventsPersist(){
  var saved=new ArrayList<String>();
  assertThrows(IllegalArgumentException.class,()->new TemplateMethodPattern.CsvImporter(saved).importDocument("  "));
  assertTrue(saved.isEmpty());
 }
}
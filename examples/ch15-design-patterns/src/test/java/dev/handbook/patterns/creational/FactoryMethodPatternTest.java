package dev.handbook.patterns.creational;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FactoryMethodPatternTest{
 @Test void subclassesChooseDifferentProducts(){
  assertEquals("{\"reference\":\"INV-1\"}",new FactoryMethodPattern.JsonExporter().export("INV-1"));
  assertEquals("\"INV-1\"",new FactoryMethodPattern.CsvExporter().export("INV-1"));
 }
 @Test void quotesAreEscapedRatherThanDeleted(){
  assertEquals("\\\"A\\\"\\\"B\\\"",new FactoryMethodPattern.CsvExporter().export("A\\\"B"));
 }
 @Test void nullRejected(){assertThrows(NullPointerException.class,()->new FactoryMethodPattern.JsonExporter().export(null));}
}
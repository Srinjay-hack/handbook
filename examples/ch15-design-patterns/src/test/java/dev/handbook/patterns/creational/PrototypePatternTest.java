package dev.handbook.patterns.creational;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PrototypePatternTest{
 @Test void copyHasIndependentMutableState(){
  var template=new PrototypePattern.OrderTemplate(List.of("SKU-1"));
  var copy=template.copy();copy.add("SKU-2");
  assertEquals(List.of("SKU-1"),template.lines());
  assertEquals(List.of("SKU-1","SKU-2"),copy.lines());
 }
 @Test void constructorDefensivelyCopies(){
  var source=new ArrayList<>(List.of("A"));var t=new PrototypePattern.OrderTemplate(source);source.add("B");
  assertEquals(List.of("A"),t.lines());
 }
}
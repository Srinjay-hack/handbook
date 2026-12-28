package dev.handbook.patterns.creational;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class BuilderPatternTest{
 @Test void constructsImmutableSnapshot(){
  var b=new BuilderPattern.InvoiceBuilder().id("INV-1").addLine(200).addLine(300);
  var result=b.build();b.addLine(100);
  assertEquals(500,result.totalMinor());assertEquals(2,result.lineAmounts().size());
  assertThrows(UnsupportedOperationException.class,()->result.lineAmounts().add(3L));
 }
 @Test void rejectsInvalidInvoice(){assertThrows(IllegalArgumentException.class,()->new BuilderPattern.InvoiceBuilder().id("x").build());}
}
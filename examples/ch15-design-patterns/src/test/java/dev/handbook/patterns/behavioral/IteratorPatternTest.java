package dev.handbook.patterns.behavioral;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IteratorPatternTest {
 @Test void traversesSnapshotInOrder(){
  var input=new ArrayList<>(List.of(new IteratorPattern.Invoice("A",1),new IteratorPattern.Invoice("B",2)));
  var batch=new IteratorPattern.InvoiceBatch(input);input.clear();
  var ids=new ArrayList<String>();for(var invoice:batch)ids.add(invoice.id());
  assertEquals(List.of("A","B"),ids);
 }
 @Test void iteratorDoesNotSupportRemoval(){
  var batch=new IteratorPattern.InvoiceBatch(List.of(new IteratorPattern.Invoice("A",1)));
  var it=batch.iterator();it.next();assertThrows(UnsupportedOperationException.class,it::remove);
 }
}
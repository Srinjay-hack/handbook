package dev.handbook.coding;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static dev.handbook.coding.CodingSolutions.*;
import static org.junit.jupiter.api.Assertions.*;

class CodingSolutionsTest {
  @Test void q229DispatchAndHiding(){assertEquals("C-instance P-static",dispatch());}
  @Test void q230OverloadNull(){assertEquals("String",overloadNull());assertEquals("Object",overloadObjectNull());}
  @Test void q231NarrowerExceptionCompiles(){assertDoesNotThrow(()->new ReaderChild().read());}
  @Test void q232StringIdentity(){assertArrayEquals(new boolean[]{false,true,true},stringEquality());}
  @Test void q233WrapperEquality(){assertTrue(boxed127Identity());assertTrue(boxed128Value());}
  @Test void q234MutableKey(){assertTrue(mutatedKeyDisappears());}
  @Test void q235ArrayBackedList(){assertEquals("x",arrayViewMutation());}
  @Test void q236StreamReuse(){assertTrue(streamCannotBeReused());}
  @Test void q237OptionalEager(){assertArrayEquals(new int[]{1},optionalEagerness());}
  @Test void q238FinallyOverridesReturn(){assertEquals(2,finallyReturn());}
  @Test void q239LinkedListEdges(){
    Linked<String> l=new Linked<>();l.insert(0,"A");l.insert(1,"C");l.insert(1,"B");
    assertEquals(3,l.size());assertEquals("B",l.get(1));assertEquals("A",l.delete(0));
    assertEquals("C",l.delete(1));assertEquals(1,l.size());
    assertThrows(IndexOutOfBoundsException.class,()->l.get(2));
    assertThrows(IndexOutOfBoundsException.class,()->l.insert(3,"x"));
  }
  @Test void q240ImmutableDto(){
    var source=new ArrayList<>(List.of(new Line("SKU",100)));
    var dto=new InvoiceDto("INV",source);source.add(new Line("SKU2",200));
    assertEquals(1,dto.lines().size());
    assertThrows(UnsupportedOperationException.class,()->dto.lines().add(new Line("X",1)));
  }
  @Test void q241TtlCache() throws Exception {
    var cache=new TtlCache<String,Integer>(Duration.ofMillis(80));
    cache.put("k",42);assertEquals(42,cache.get("k"));
    Thread.sleep(140);assertNull(cache.get("k"));cache.cleanup();assertEquals(0,cache.size());
  }
  @Test void q242Alternation() throws Exception {
    assertEquals(List.of(1,2,3,4,5,6,7),alternating(7));
    assertTrue(alternating(0).isEmpty());
  }
  @Test void q243BoundedProducerConsumer() throws Exception {
    assertEquals(List.of(1,2,3,4,5,6),producerConsumer(List.of(1,2,3,4,5,6)));
    assertTrue(producerConsumer(List.of()).isEmpty());
  }
  @Test void q244AtomicReservation() throws Exception {
    Inventory stock=new Inventory(12);
    ExecutorService pool=Executors.newFixedThreadPool(12);
    try{
      List<Future<Boolean>> outcomes=new ArrayList<>();
      for(int i=0;i<120;i++)outcomes.add(pool.submit(stock::reserve));
      int successes=0;for(Future<Boolean> f:outcomes)if(f.get())successes++;
      assertEquals(12,successes);assertEquals(0,stock.remaining());
    }finally{pool.shutdownNow();}
  }
  @Test void q245Streams(){
    assertEquals('w',firstUnique("swiss").orElseThrow());
    assertEquals(0x1F600,firstUnique("a😀a").orElseThrow());
    var employees=List.of(new Employee("A",100),new Employee("B",200),
      new Employee("A",200),new Employee("A",150));
    assertEquals(3L,byDept(employees).get("A"));
    assertEquals(150,secondDistinctSalary(employees).orElseThrow());
    assertEquals(150,secondDistinctSalaryLinear(employees).orElseThrow());
    assertTrue(secondDistinctSalaryLinear(List.of(new Employee("A",5))).isEmpty());
  }
  @Test void q246Collector(){
    assertEquals("A,B,C",Stream.of("A","B","C").collect(joined()));
    assertEquals("A,B,C",Stream.of("A","B","C").parallel().collect(joined()));
  }
  @Test void q247MvcTestsInChapter08(){assertTrue(true); /* See Chapter 08 MockMvc tests. */}
  @Test void q248IdempotentInboxConcurrent() throws Exception {
    var inbox=new IdempotentInbox();ExecutorService pool=Executors.newFixedThreadPool(8);
    try {
      List<Future<Boolean>> fs=new ArrayList<>();
      for(int i=0;i<100;i++)fs.add(pool.submit(()->inbox.process("E1","hash")));
      int successes=0;for(var f:fs)if(f.get())successes++;
      assertEquals(1,successes);
      assertThrows(IllegalArgumentException.class,()->inbox.process("E1","other"));
    }finally{pool.shutdownNow();}
  }
}

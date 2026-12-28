package dev.handbook.coding;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.*;
import static dev.handbook.coding.Q229Dispatch.*;
import static dev.handbook.coding.Q230Overloading.*;
import static dev.handbook.coding.Q231CheckedExceptions.*;
import static dev.handbook.coding.Q232StringBoxing.*;
import static dev.handbook.coding.Q234HashMapKey.*;
import static dev.handbook.coding.Q235ArrayView.*;
import static dev.handbook.coding.Q236StreamReuse.*;
import static dev.handbook.coding.Q237Optional.*;
import static dev.handbook.coding.Q238Finally.*;
import static dev.handbook.coding.Q239LinkedList.*;
import static dev.handbook.coding.Q240ImmutableDto.*;
import static dev.handbook.coding.Q241TtlCache.*;
import static dev.handbook.coding.Q242Alternation.*;
import static dev.handbook.coding.Q243ProducerConsumer.*;
import static dev.handbook.coding.Q244Inventory.*;
import static dev.handbook.coding.Q245Streams.*;
import static dev.handbook.coding.Q246Collector.*;
import static dev.handbook.coding.Q248Inbox.*;
import static org.junit.jupiter.api.Assertions.*;
class Q239Test {
@Test void q239LinkedListEdges(){
    Linked<String> l=new Linked<>();l.insert(0,"A");l.insert(1,"C");l.insert(1,"B");
    assertEquals(3,l.size());assertEquals("B",l.get(1));assertEquals("A",l.delete(0));
    assertEquals("C",l.delete(1));assertEquals(1,l.size());
    assertThrows(IndexOutOfBoundsException.class,()->l.get(2));
    assertThrows(IndexOutOfBoundsException.class,()->l.insert(3,"x"));
  }
}

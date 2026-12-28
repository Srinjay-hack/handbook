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
class Q244Test {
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
}

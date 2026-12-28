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
class Q248Test {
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

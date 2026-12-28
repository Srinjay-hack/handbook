package dev.handbook.reliability;

import org.junit.jupiter.api.Test;
import dev.handbook.reliability.inbox.Inbox;
import dev.handbook.reliability.retry.*;
import dev.handbook.reliability.bulkhead.Bulkhead;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class ReliabilityTest {
  @Test void duplicateAndConflictingPayload() {
    var inbox=new Inbox();
    assertTrue(inbox.accept("E1","hash1"));
    assertFalse(inbox.accept("E1","hash1"));
    assertThrows(IllegalArgumentException.class,()->inbox.accept("E1","different"));
  }
  @Test void concurrentEventHasSingleWinner() throws Exception {
    var inbox=new Inbox();
    ExecutorService pool=Executors.newFixedThreadPool(8);
    try {
      List<Future<Boolean>> futures=new ArrayList<>();
      for(int i=0;i<100;i++)futures.add(pool.submit(()->inbox.accept("event","same")));
      int wins=0;for(var f:futures)if(f.get())wins++;
      assertEquals(1,wins);assertEquals(1,inbox.size());
    }finally{pool.shutdownNow();}
  }
  @Test void boundedRetryDoesNotRetryPermanentFailure() {
    AtomicInteger n=new AtomicInteger();
    assertEquals("ok",RetryPolicy.execute(()->{
      if(n.incrementAndGet()<3)throw new TransientFailure("retry");
      return "ok";
    },3));assertEquals(3,n.get());
    AtomicInteger permanent=new AtomicInteger();
    assertThrows(IllegalArgumentException.class,()->RetryPolicy.execute(()->{
      permanent.incrementAndGet();throw new IllegalArgumentException("invalid");
    },5));
    assertEquals(1,permanent.get());
  }
  @Test void bulkheadRejectsAndReleases() throws Exception {
    var b=new Bulkhead(1);
    CountDownLatch acquired=new CountDownLatch(1),release=new CountDownLatch(1);
    ExecutorService pool=Executors.newSingleThreadExecutor();
    try {
      Future<String> f=pool.submit(()->b.invoke(()->{
        acquired.countDown();
        try {if(!release.await(3,TimeUnit.SECONDS))throw new IllegalStateException("timeout");}
        catch(InterruptedException e){Thread.currentThread().interrupt();throw new RuntimeException(e);}
        return "done";
      }));
      assertTrue(acquired.await(3,TimeUnit.SECONDS));
      assertThrows(IllegalStateException.class,()->b.invoke(()->"no"));
      release.countDown();assertEquals("done",f.get(3,TimeUnit.SECONDS));
      assertThrows(IllegalArgumentException.class,()->b.invoke(()->{throw new IllegalArgumentException();}));
      assertEquals(1,b.free());
    }finally{release.countDown();pool.shutdownNow();}
  }
}

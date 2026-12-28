package dev.handbook.design;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.api.Assertions.*;

class DesignLabTest {
  @Test void q249Registry(){
    var reg=new DesignLab.PaymentRegistry(Map.of("mock",
      (DesignLab.PaymentStrategy)p->new DesignLab.Receipt("mock",p.requestId())));
    assertEquals("A",reg.pay("mock",new DesignLab.Payment("A",100)).reference());
    assertThrows(IllegalArgumentException.class,()->reg.pay("unknown",new DesignLab.Payment("A",1)));
  }
  @Test void q250Parking(){
    var lot=new DesignLab.ParkingLot(List.of(DesignLab.Size.SMALL,DesignLab.Size.LARGE));
    var ticket=lot.enter(DesignLab.Size.LARGE,0).orElseThrow();
    assertEquals(1,ticket.spot());
    assertTrue(lot.enter(DesignLab.Size.LARGE,0).isEmpty());
    assertEquals(200,lot.exit(ticket,2000,millis->millis/10));
    assertEquals(0,lot.active());
    assertThrows(IllegalStateException.class,()->lot.exit(ticket,2000,millis->0));
  }
  @Test void q251Workflow(){
    List<String> results=Collections.synchronizedList(new ArrayList<>());
    var w=new DesignLab.Workflow(Runnable::run);
    w.run(List.of(
      new DesignLab.Workflow.Task("a",List.of(),()->results.add("a")),
      new DesignLab.Workflow.Task("b",List.of("a"),()->results.add("b")),
      new DesignLab.Workflow.Task("c",List.of("a"),()->results.add("c")),
      new DesignLab.Workflow.Task("d",List.of("b","c"),()->results.add("d"))));
    assertEquals("a",results.get(0));assertEquals("d",results.get(3));
    assertThrows(IllegalArgumentException.class,()->w.run(List.of(
      new DesignLab.Workflow.Task("x",List.of("y"),()->{}),
      new DesignLab.Workflow.Task("y",List.of("x"),()->{}))));
  }
  @Test void q252HistoricalReads(){
    var kv=new DesignLab.SnapshotStore<String,String>();
    assertEquals(1,kv.put("k","v1"));long snap=kv.snapshot();
    kv.put("k","v2");assertEquals("v1",kv.get("k",snap));
    assertEquals("v2",kv.get("k",kv.snapshot()));
  }
  @Test void q253Scheduler() throws Exception {
    CountDownLatch done=new CountDownLatch(1);
    try(var s=new DesignLab.JobScheduler()){
      s.schedule("job",done::countDown,Duration.ZERO,Duration.ofSeconds(1));
      assertTrue(done.await(3,TimeUnit.SECONDS));
    }
  }
  @Test void q254ReadQuota() throws Exception {
    var quota=new DesignLab.ReadQuota(1);
    CountDownLatch entered=new CountDownLatch(1),release=new CountDownLatch(1);
    var pool=Executors.newSingleThreadExecutor();
    try{
      Future<Integer> f=pool.submit(()->quota.read(()->{
        entered.countDown();release.await(3,TimeUnit.SECONDS);return 1;
      }));
      assertTrue(entered.await(3,TimeUnit.SECONDS));
      assertThrows(RejectedExecutionException.class,()->quota.read(()->2));
      release.countDown();assertEquals(1,f.get(3,TimeUnit.SECONDS));
      assertEquals(1,quota.available());
    }finally{release.countDown();pool.shutdownNow();}
  }
  @Test void q255NoDoubleBooking() throws Exception {
    var booking=new DesignLab.TicketBooking();
    var pool=Executors.newFixedThreadPool(8);
    try{
      List<Future<Boolean>> outcomes=new ArrayList<>();
      for(int i=0;i<60;i++)outcomes.add(pool.submit(()->booking.book("show","A1")));
      int success=0;for(var f:outcomes)if(f.get())success++;
      assertEquals(1,success);
    }finally{pool.shutdownNow();}
  }
  @Test void q256AtomicStock(){
    var inv=new DesignLab.FoodInventory();
    var a=new DesignLab.StockKey("A","rice");
    var b=new DesignLab.StockKey("B","rice");
    inv.set(a,3);inv.set(b,1);
    assertFalse(inv.reserve(Map.of(a,2,b,2)));
    assertEquals(3,inv.remaining(a));
    assertTrue(inv.reserve(Map.of(a,2,b,1)));
    assertEquals(1,inv.remaining(a));assertEquals(0,inv.remaining(b));
  }
  @Test void q257NotificationRetry(){
    AtomicInteger calls=new AtomicInteger();
    var svc=new DesignLab.Notifications(Map.of("mail",(DesignLab.Channel)(to,text)->{
      if(calls.incrementAndGet()<3)throw new DesignLab.TransientDeliveryException();
    }));
    svc.send("mail","a@example.test","hi",3);assertEquals(3,calls.get());
  }
  @Test void q258Shuffle(){
    var player=new DesignLab.MusicPlayer(List.of("A","B","C","D"),7);
    Set<String> unique=new HashSet<>();
    for(int i=0;i<4;i++)unique.add(player.next());
    assertEquals(4,unique.size());
    assertTrue(player.previous().isPresent());
  }
  @Test void q259SubscriptionOffsets(){
    var bus=new DesignLab.PubSub();bus.subscribe("audit");bus.subscribe("search");
    bus.publish("created");
    assertEquals(1,bus.poll("audit",10).size());
    bus.acknowledge("audit",1);
    assertEquals(0,bus.poll("audit",10).size());
    assertEquals(1,bus.poll("search",10).size());
  }
  @Test void q260InvoiceAudit(){
    var p=new DesignLab.InvoicePipeline();
    assertTrue(p.accept("INV-1"));assertFalse(p.accept("INV-1"));
    p.transition("INV-1",DesignLab.InvoiceStatus.SUBMITTED);
    p.transition("INV-1",DesignLab.InvoiceStatus.CONFIRMED);
    assertEquals(3,p.history().size());
    assertThrows(IllegalStateException.class,()->p.transition("INV-1",DesignLab.InvoiceStatus.SUBMITTED));
  }
  @Test void q261RateLimit(){
    AtomicLong clock=new AtomicLong();
    var limiter=new DesignLab.RateLimiter(2,Duration.ofSeconds(1),clock::get);
    assertTrue(limiter.allow("tenant"));assertTrue(limiter.allow("tenant"));
    assertFalse(limiter.allow("tenant"));
    clock.set(Duration.ofSeconds(1).toNanos());
    assertTrue(limiter.allow("tenant"));
  }
  @Test void q262LruAndTtl(){
    AtomicLong clock=new AtomicLong();
    var cache=new DesignLab.LruTtlCache<String,Integer>(2,Duration.ofSeconds(2),clock::get);
    cache.put("a",1);cache.put("b",2);assertEquals(1,cache.get("a"));
    cache.put("c",3);assertNull(cache.get("b"));assertEquals(2,cache.size());
    clock.set(Duration.ofSeconds(3).toNanos());assertNull(cache.get("a"));
  }
  @Test void q263InvariantsAcrossModels(){
    var quota=new DesignLab.ReadQuota(1);
    assertThrows(IllegalArgumentException.class,()->new DesignLab.ReadQuota(0));
    assertThrows(IllegalArgumentException.class,()->new DesignLab.RateLimiter(0,Duration.ofSeconds(1),()->0L));
    assertThrows(IllegalArgumentException.class,()->new DesignLab.FoodInventory().set(
      new DesignLab.StockKey("x","y"),-1));
  }
}

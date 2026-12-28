package dev.handbook.design;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.api.Assertions.*;
import dev.handbook.design.payment.PaymentDesign;
import dev.handbook.design.parking.ParkingDesign;
import dev.handbook.design.workflow.WorkflowDesign;
import dev.handbook.design.snapshot.SnapshotDesign;
import dev.handbook.design.scheduler.SchedulerDesign;
import dev.handbook.design.quota.ReadQuotaDesign;
import dev.handbook.design.booking.BookingDesign;
import dev.handbook.design.inventory.InventoryDesign;
import dev.handbook.design.notification.NotificationDesign;
import dev.handbook.design.music.MusicDesign;
import dev.handbook.design.pubsub.PubSubDesign;
import dev.handbook.design.invoice.InvoiceDesign;
import dev.handbook.design.ratelimit.RateLimitDesign;
import dev.handbook.design.cache.CacheDesign;
class Q254Test {
  @Test void q254ReadQuota() throws Exception {
    var quota=new ReadQuotaDesign.ReadQuota(1);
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
}

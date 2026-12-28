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
class Q253Test {
  @Test void q253Scheduler() throws Exception {
    CountDownLatch done=new CountDownLatch(1);
    try(var s=new SchedulerDesign.JobScheduler()){
      s.schedule("job",done::countDown,Duration.ZERO,Duration.ofSeconds(1));
      assertTrue(done.await(3,TimeUnit.SECONDS));
    }
  }

  @Test void zeroDelayJobsDoNotLeakRegistration() throws Exception {
    try(var scheduler=new SchedulerDesign.JobScheduler()) {
      int jobs=25;
      CountDownLatch finished=new CountDownLatch(jobs);
      for(int i=0;i<jobs;i++)
        scheduler.schedule("fast-"+i,finished::countDown,Duration.ZERO,Duration.ofSeconds(3));
      assertTrue(finished.await(5,TimeUnit.SECONDS));
      long until=System.nanoTime()+TimeUnit.SECONDS.toNanos(3);
      while(scheduler.pending()!=0&&System.nanoTime()<until)Thread.sleep(5);
      assertEquals(0,scheduler.pending(),"completed IDs must be removed");
    }
  }

  @Test void slowJobDoesNotBlockNextDueJob() throws Exception {
    CountDownLatch running=new CountDownLatch(1),release=new CountDownLatch(1),quick=new CountDownLatch(1);
    try(var scheduler=new SchedulerDesign.JobScheduler()){
      scheduler.schedule("slow",()->{
        running.countDown();
        try{release.await(3,TimeUnit.SECONDS);}catch(InterruptedException ex){
          Thread.currentThread().interrupt();
        }
      },Duration.ZERO,Duration.ofSeconds(2));
      assertTrue(running.await(2,TimeUnit.SECONDS));
      assertThrows(IllegalArgumentException.class,()->scheduler.schedule(
        "slow",()->{},Duration.ZERO,Duration.ofSeconds(1)));
      scheduler.schedule("quick",quick::countDown,Duration.ZERO,Duration.ofSeconds(1));
      assertTrue(quick.await(1,TimeUnit.SECONDS),"timer must not block on slow worker");
    }finally{release.countDown();}
  }

}

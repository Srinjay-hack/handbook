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
class Q262Test {
  @Test void q262LruAndTtl(){
    AtomicLong clock=new AtomicLong();
    var cache=new CacheDesign.LruTtlCache<String,Integer>(2,Duration.ofSeconds(2),clock::get);
    cache.put("a",1);cache.put("b",2);assertEquals(1,cache.get("a"));
    cache.put("c",3);assertNull(cache.get("b"));assertEquals(2,cache.size());
    clock.set(Duration.ofSeconds(3).toNanos());assertNull(cache.get("a"));
  }
}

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
class Q261Test {
  @Test void q261RateLimit(){
    AtomicLong clock=new AtomicLong();
    var limiter=new RateLimitDesign.RateLimiter(2,Duration.ofSeconds(1),clock::get);
    assertTrue(limiter.allow("tenant"));assertTrue(limiter.allow("tenant"));
    assertFalse(limiter.allow("tenant"));
    clock.set(Duration.ofSeconds(1).toNanos());
    assertTrue(limiter.allow("tenant"));
  }
}

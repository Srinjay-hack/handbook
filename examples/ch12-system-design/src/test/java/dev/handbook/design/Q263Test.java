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
class Q263Test {
  @Test void q263InvariantsAcrossModels(){
    var quota=new ReadQuotaDesign.ReadQuota(1);
    assertThrows(IllegalArgumentException.class,()->new ReadQuotaDesign.ReadQuota(0));
    assertThrows(IllegalArgumentException.class,()->new RateLimitDesign.RateLimiter(0,Duration.ofSeconds(1),()->0L));
    assertThrows(IllegalArgumentException.class,()->new InventoryDesign.FoodInventory().set(
      new InventoryDesign.StockKey("x","y"),-1));
  }
}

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
class Q256Test {
  @Test void q256AtomicStock(){
    var inv=new InventoryDesign.FoodInventory();
    var a=new InventoryDesign.StockKey("A","rice");
    var b=new InventoryDesign.StockKey("B","rice");
    inv.set(a,3);inv.set(b,1);
    assertFalse(inv.reserve(Map.of(a,2,b,2)));
    assertEquals(3,inv.remaining(a));
    assertTrue(inv.reserve(Map.of(a,2,b,1)));
    assertEquals(1,inv.remaining(a));assertEquals(0,inv.remaining(b));
  }
}

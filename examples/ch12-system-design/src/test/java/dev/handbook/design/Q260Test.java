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
class Q260Test {
  @Test void q260InvoiceAudit(){
    var p=new InvoiceDesign.InvoicePipeline();
    assertTrue(p.accept("INV-1"));assertFalse(p.accept("INV-1"));
    p.transition("INV-1",InvoiceDesign.InvoiceStatus.SUBMITTED);
    p.transition("INV-1",InvoiceDesign.InvoiceStatus.CONFIRMED);
    assertEquals(3,p.history().size());
    assertThrows(IllegalStateException.class,()->p.transition("INV-1",InvoiceDesign.InvoiceStatus.SUBMITTED));
  }

  @Test void onlyExplicitStateEdgesAreAllowed() {
    var pipeline=new InvoiceDesign.InvoicePipeline();
    assertTrue(pipeline.accept("inv2"));
    assertThrows(IllegalStateException.class,()->pipeline.transition("inv2",InvoiceDesign.InvoiceStatus.CONFIRMED));
    assertThrows(IllegalStateException.class,()->pipeline.transition("inv2",InvoiceDesign.InvoiceStatus.ACCEPTED));
    assertEquals(1,pipeline.history().size());
    pipeline.transition("inv2",InvoiceDesign.InvoiceStatus.FAILED);
    assertThrows(IllegalStateException.class,()->pipeline.transition("inv2",InvoiceDesign.InvoiceStatus.SUBMITTED));
    assertEquals(2,pipeline.history().size());
  }

}

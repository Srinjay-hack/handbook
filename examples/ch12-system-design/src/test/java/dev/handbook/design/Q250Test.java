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
class Q250Test {
  @Test void q250Parking(){
    var lot=new ParkingDesign.ParkingLot(List.of(ParkingDesign.Size.SMALL,ParkingDesign.Size.LARGE));
    var ticket=lot.enter(ParkingDesign.Size.LARGE,0).orElseThrow();
    assertEquals(1,ticket.spot());
    assertTrue(lot.enter(ParkingDesign.Size.LARGE,0).isEmpty());
    assertEquals(200,lot.exit(ticket,2000,millis->millis/10));
    assertEquals(0,lot.active());
    assertThrows(IllegalStateException.class,()->lot.exit(ticket,2000,millis->0));
  }

  @Test void pricingFailureDoesNotLoseActiveTicket() {
    var lot=new ParkingDesign.ParkingLot(List.of(ParkingDesign.Size.SMALL));
    var ticket=lot.enter(ParkingDesign.Size.SMALL,0).orElseThrow();
    assertThrows(IllegalArgumentException.class,()->lot.exit(ticket,1000,t->{
      throw new IllegalArgumentException("pricing unavailable");
    }));
    assertEquals(1,lot.active());
    assertThrows(IllegalArgumentException.class,()->lot.exit(ticket,1000,t->-1));
    assertEquals(1,lot.active());
    assertEquals(100,lot.exit(ticket,1000,t->100));
    assertEquals(0,lot.active());
  }

}

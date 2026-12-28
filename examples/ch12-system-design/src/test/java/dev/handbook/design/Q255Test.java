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
class Q255Test {
  @Test void q255NoDoubleBooking() throws Exception {
    var booking=new BookingDesign.TicketBooking();
    var pool=Executors.newFixedThreadPool(8);
    try{
      List<Future<Boolean>> outcomes=new ArrayList<>();
      for(int i=0;i<60;i++)outcomes.add(pool.submit(()->booking.book("show","A1")));
      int success=0;for(var f:outcomes)if(f.get())success++;
      assertEquals(1,success);
    }finally{pool.shutdownNow();}
  }

  @Test void compositeSeatKeyCannotCollideOnDelimiters(){
    var booking=new BookingDesign.TicketBooking();
    assertTrue(booking.book("show:A","1"));
    assertTrue(booking.book("show","A:1"),"distinct pairs must remain distinct");
    assertFalse(booking.book("show:A","1"));
    assertTrue(booking.isBooked("show:A","1"));
    assertTrue(booking.isBooked("show","A:1"));
    assertThrows(IllegalArgumentException.class,()->booking.book("","A1"));
  }

}

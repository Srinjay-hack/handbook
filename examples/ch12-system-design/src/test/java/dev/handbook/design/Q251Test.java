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
class Q251Test {
  @Test void q251Workflow(){
    List<String> results=Collections.synchronizedList(new ArrayList<>());
    var w=new WorkflowDesign.Workflow(Runnable::run);
    w.run(List.of(
      new WorkflowDesign.Workflow.Task("a",List.of(),()->results.add("a")),
      new WorkflowDesign.Workflow.Task("b",List.of("a"),()->results.add("b")),
      new WorkflowDesign.Workflow.Task("c",List.of("a"),()->results.add("c")),
      new WorkflowDesign.Workflow.Task("d",List.of("b","c"),()->results.add("d"))));
    assertEquals("a",results.get(0));assertEquals("d",results.get(3));
    assertThrows(IllegalArgumentException.class,()->w.run(List.of(
      new WorkflowDesign.Workflow.Task("x",List.of("y"),()->{}),
      new WorkflowDesign.Workflow.Task("y",List.of("x"),()->{}))));
  }

  @Test void cycleAndMissingDependenciesCannotRunAnyTask() {
    var count=new AtomicInteger();
    var workflow=new WorkflowDesign.Workflow(Runnable::run);
    assertThrows(IllegalArgumentException.class,()->workflow.run(List.of(
      new WorkflowDesign.Workflow.Task("early",List.of(),count::incrementAndGet),
      new WorkflowDesign.Workflow.Task("x",List.of("y"),count::incrementAndGet),
      new WorkflowDesign.Workflow.Task("y",List.of("x"),count::incrementAndGet))));
    assertEquals(0,count.get(),"invalid DAG must not run independent tasks");
    assertThrows(IllegalArgumentException.class,()->workflow.run(List.of(
      new WorkflowDesign.Workflow.Task("early",List.of(),count::incrementAndGet),
      new WorkflowDesign.Workflow.Task("x",List.of("missing"),count::incrementAndGet))));
    assertEquals(0,count.get());
  }

}

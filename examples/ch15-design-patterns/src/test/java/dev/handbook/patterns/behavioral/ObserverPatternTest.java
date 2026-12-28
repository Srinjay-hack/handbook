package dev.handbook.patterns.behavioral;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ObserverPatternTest{
 @Test void subscribersReceiveEventsAndCanUnsubscribe() throws Exception{
  var bus=new ObserverPattern.EventBus();var seen=new ArrayList<String>();
  var sub=bus.subscribe(e->seen.add(e.orderId()));bus.publish(new ObserverPattern.OrderEvent("O1","CREATED"));
  sub.close();bus.publish(new ObserverPattern.OrderEvent("O2","CREATED"));
  assertEquals(List.of("O1"),seen);assertEquals(0,bus.listenerCount());
 }
 @Test void callbackFailurePropagatesSynchronously(){
  var bus=new ObserverPattern.EventBus();bus.subscribe(e->{throw new IllegalStateException("subscriber");});
  assertThrows(IllegalStateException.class,()->bus.publish(new ObserverPattern.OrderEvent("O","X")));
 }
}
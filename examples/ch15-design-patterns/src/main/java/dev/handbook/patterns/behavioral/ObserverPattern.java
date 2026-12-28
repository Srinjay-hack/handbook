package dev.handbook.patterns.behavioral;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
/** Synchronous in-process Observer, with no broker replay or durable delivery. */
public final class ObserverPattern{
 private ObserverPattern(){}
 public record OrderEvent(String orderId,String type){}
 public static final class EventBus{
  private final CopyOnWriteArrayList<Consumer<OrderEvent>> listeners=new CopyOnWriteArrayList<>();
  public AutoCloseable subscribe(Consumer<OrderEvent> consumer){
   Objects.requireNonNull(consumer);listeners.add(consumer);return ()->listeners.remove(consumer);
  }
  public void publish(OrderEvent event){for(var listener:listeners)listener.accept(event);}
  public int listenerCount(){return listeners.size();}
 }
}
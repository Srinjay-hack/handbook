package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q243. */
public final class Q243ProducerConsumer {
  private Q243ProducerConsumer(){}
public static List<Integer> producerConsumer(List<Integer> values) throws InterruptedException {
    BlockingQueue<Integer> queue=new ArrayBlockingQueue<>(2);
    int poison=Integer.MIN_VALUE;
    if(values.contains(poison))throw new IllegalArgumentException("sentinel reserved");
    List<Integer> output=new ArrayList<>();
    Thread producer=new Thread(()->{
      try {for(int value:values)queue.put(value);queue.put(poison);}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    Thread consumer=new Thread(()->{
      try {while(true){int value=queue.take();if(value==poison)return;output.add(value);}}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    consumer.start();producer.start();producer.join();consumer.join();return output;
  }
}

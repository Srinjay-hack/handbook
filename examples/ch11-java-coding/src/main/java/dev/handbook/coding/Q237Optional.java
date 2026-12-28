package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q237. */
public final class Q237Optional {
  private Q237Optional(){}
public static int[] optionalEagerness(){
    AtomicInteger count=new AtomicInteger();
    Optional.of("present").orElse(expensive(count));
    Optional.of("present").orElseGet(()->expensive(count));
    return new int[]{count.get()};
  }
  private static String expensive(AtomicInteger c){c.incrementAndGet();return "fallback";}
}

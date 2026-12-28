package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q246. */
public final class Q246Collector {
  private Q246Collector(){}
public static Collector<String,StringBuilder,String> joined(){
    return Collector.of(StringBuilder::new,
      (a,s)->{if(a.length()>0)a.append(",");a.append(s);},
      (a,b)->{if(b.length()>0){if(a.length()>0)a.append(",");a.append(b);}return a;},
      StringBuilder::toString);
  }
}

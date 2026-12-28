package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q236. */
public final class Q236StreamReuse {
  private Q236StreamReuse(){}
public static boolean streamCannotBeReused(){
    Stream<Integer> s=Stream.of(1,2,3);s.count();
    try{s.findFirst();return false;}
    catch(IllegalStateException expected){return true;}
  }
}

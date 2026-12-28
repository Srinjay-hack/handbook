package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q235. */
public final class Q235ArrayView {
  private Q235ArrayView(){}
public static String arrayViewMutation(){
    String[] raw={"a","b"};List<String> list=Arrays.asList(raw);
    list.set(0,"x");
    try {list.add("c");throw new AssertionError("unexpected add");}
    catch(UnsupportedOperationException expected){return raw[0];}
  }
}

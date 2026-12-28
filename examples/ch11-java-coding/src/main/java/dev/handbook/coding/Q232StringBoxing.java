package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q232. */
public final class Q232StringBoxing {
  private Q232StringBoxing(){}
public static boolean[] stringEquality(){
    String a=new String("invoice"),b=new String("invoice");
    return new boolean[]{a==b,a.equals(b),a.intern()==b.intern()};
  }
  public static boolean boxed127Identity(){Integer a=127,b=127;return a==b;}
  public static boolean boxed128Value(){Integer a=128,b=128;return a.equals(b);}
}

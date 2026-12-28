package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q230. */
public final class Q230Overloading {
  private Q230Overloading(){}
static String f(Object o){return "Object";}static String f(String s){return "String";}
  public static String overloadNull(){return f(null);}
  public static String overloadObjectNull(){Object x=null;return f(x);}
}

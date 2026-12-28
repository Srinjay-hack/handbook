package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q229. */
public final class Q229Dispatch {
  private Q229Dispatch(){}
static class Parent { String instance(){return "P-instance";} static String stat(){return "P-static";} }
  static class Child extends Parent { @Override String instance(){return "C-instance";} static String stat(){return "C-static";} }
  public static String dispatch(){Parent p=new Child();return p.instance()+" "+p.stat();}
}

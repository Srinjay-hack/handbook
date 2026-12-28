package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q244. */
public final class Q244Inventory {
  private Q244Inventory(){}
public static final class Inventory {
    private final AtomicInteger remaining;
    public Inventory(int quantity){if(quantity<0)throw new IllegalArgumentException();
      remaining=new AtomicInteger(quantity);}
    public boolean reserve(){
      while(true){int old=remaining.get();if(old==0)return false;
        if(remaining.compareAndSet(old,old-1))return true;}
    }
    public int remaining(){return remaining.get();}
  }
}

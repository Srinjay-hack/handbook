package dev.handbook.design.inventory;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q256: standalone, single-JVM learning model. */
public final class InventoryDesign {
  private InventoryDesign() {}

public record StockKey(String store,String sku){}
  public static final class FoodInventory {
    private final Map<StockKey,Integer> units=new HashMap<>();
    public synchronized void set(StockKey k,int qty){if(qty<0)throw new IllegalArgumentException();units.put(k,qty);}
    public synchronized boolean reserve(Map<StockKey,Integer> request) {
      for(var e:request.entrySet())
        if(e.getValue()<=0||units.getOrDefault(e.getKey(),0)<e.getValue())return false;
      request.forEach((key,amount)->units.put(key,units.get(key)-amount));
      return true;
    }
    public synchronized int remaining(StockKey key){return units.getOrDefault(key,0);}
  }
}

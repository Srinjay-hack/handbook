package dev.handbook.design.cache;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q262: standalone, single-JVM learning model. */
public final class CacheDesign {
  private CacheDesign() {}

public static final class LruTtlCache<K,V> {
    private record Entry<V>(V value,long until){}
    private final int capacity;private final long ttlNanos;private final LongSupplier ticker;
    private final LinkedHashMap<K,Entry<V>> map=new LinkedHashMap<>(16,.75f,true);
    public LruTtlCache(int capacity,Duration ttl,LongSupplier ticker){
      if(capacity<1||ttl.isZero()||ttl.isNegative())throw new IllegalArgumentException();
      this.capacity=capacity;this.ttlNanos=ttl.toNanos();this.ticker=ticker;
    }
    public synchronized void put(K key,V value){
      map.put(key,new Entry<>(value,ticker.getAsLong()+ttlNanos));
      while(map.size()>capacity)map.remove(map.keySet().iterator().next());
    }
    public synchronized V get(K key){
      Entry<V> e=map.get(key);if(e==null)return null;
      if(ticker.getAsLong()-e.until()>=0){map.remove(key);return null;}
      return e.value();
    }
    public synchronized int size(){return map.size();}
  }
}

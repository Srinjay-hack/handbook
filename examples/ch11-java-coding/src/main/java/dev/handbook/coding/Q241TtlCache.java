package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q241. */
public final class Q241TtlCache {
  private Q241TtlCache(){}
public static final class TtlCache<K,V> {
    private record Entry<V>(V value,long deadline){}
    private final ConcurrentHashMap<K,Entry<V>> map=new ConcurrentHashMap<>();
    private final long ttlNanos;
    public TtlCache(Duration ttl){
      Objects.requireNonNull(ttl);
      if(ttl.isZero()||ttl.isNegative()||ttl.compareTo(Duration.ofDays(1))>0)
        throw new IllegalArgumentException("ttl must be >0 and <=1 day");
      ttlNanos=ttl.toNanos();
    }
    public void put(K key,V value){map.put(Objects.requireNonNull(key),
      new Entry<>(Objects.requireNonNull(value),System.nanoTime()+ttlNanos));}
    public V get(K key){
      Entry<V> v=map.computeIfPresent(key,(k,old)->
        System.nanoTime()-old.deadline>=0?null:old);
      return v==null?null:v.value;
    }
    public void cleanup(){map.entrySet().removeIf(e->System.nanoTime()-e.getValue().deadline>=0);}
    public int size(){return map.size();}
  }
}

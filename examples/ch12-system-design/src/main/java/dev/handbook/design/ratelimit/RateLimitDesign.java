package dev.handbook.design.ratelimit;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q261: standalone, single-JVM learning model. */
public final class RateLimitDesign {
  private RateLimitDesign() {}

public static final class RateLimiter {
    private record Bucket(long window,int count){}
    private final Map<String,Bucket> buckets=new HashMap<>();
    private final int limit;private final long windowNanos;private final LongSupplier ticker;
    public RateLimiter(int limit,Duration window,LongSupplier ticker){
      if(limit<1||window.isZero()||window.isNegative())throw new IllegalArgumentException();
      this.limit=limit;this.windowNanos=window.toNanos();this.ticker=ticker;
    }
    public synchronized boolean allow(String key){
      long now=ticker.getAsLong(),start=Math.floorDiv(now,windowNanos)*windowNanos;
      Bucket b=buckets.get(key);int count=(b==null||b.window()!=start)?0:b.count();
      if(count>=limit)return false;
      buckets.put(key,new Bucket(start,count+1));return true;
    }
  }
}

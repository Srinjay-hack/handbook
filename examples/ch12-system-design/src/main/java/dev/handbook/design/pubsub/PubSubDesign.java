package dev.handbook.design.pubsub;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q259: standalone, single-JVM learning model. */
public final class PubSubDesign {
  private PubSubDesign() {}

public record Event(long offset,String payload){}
  public static final class PubSub {
    private final List<Event> log=new ArrayList<>();
    private final Map<String,Integer> cursors=new HashMap<>();
    public synchronized void subscribe(String name){cursors.putIfAbsent(name,0);}
    public synchronized long publish(String payload){long off=log.size();log.add(new Event(off,payload));return off;}
    public synchronized List<Event> poll(String subscriber,int limit) {
      Integer from=cursors.get(subscriber);if(from==null)throw new IllegalArgumentException("unknown subscriber");
      return List.copyOf(log.subList(from,Math.min(log.size(),from+Math.max(0,limit))));
    }
    public synchronized void acknowledge(String subscriber,long nextOffset) {
      Integer old=cursors.get(subscriber);
      if(old==null||nextOffset<old||nextOffset>log.size())throw new IllegalArgumentException();
      cursors.put(subscriber,Math.toIntExact(nextOffset));
    }
  }
}

package dev.handbook.design.snapshot;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q252: standalone, single-JVM learning model. */
public final class SnapshotDesign {
  private SnapshotDesign() {}

public static final class SnapshotStore<K,V> {
    private final Map<K,NavigableMap<Long,V>> histories=new HashMap<>();
    private long revision;
    public synchronized long put(K key,V value) {
      Objects.requireNonNull(key);
      histories.computeIfAbsent(key,k->new TreeMap<>()).put(++revision,value);
      return revision;
    }
    public synchronized long snapshot(){return revision;}
    public synchronized V get(K key,long version) {
      var history=histories.get(key);if(history==null)return null;
      var entry=history.floorEntry(version);return entry==null?null:entry.getValue();
    }
  }
}

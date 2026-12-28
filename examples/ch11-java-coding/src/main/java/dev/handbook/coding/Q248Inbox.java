package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q248. */
public final class Q248Inbox {
  private Q248Inbox(){}
public static final class IdempotentInbox {
    private final ConcurrentHashMap<String,String> seen=new ConcurrentHashMap<>();
    public boolean process(String id,String payloadHash) {
      Objects.requireNonNull(id);Objects.requireNonNull(payloadHash);
      String old=seen.putIfAbsent(id,payloadHash);
      if(old!=null&&!old.equals(payloadHash))throw new IllegalArgumentException("conflicting payload");
      return old==null;
    }
  }
}

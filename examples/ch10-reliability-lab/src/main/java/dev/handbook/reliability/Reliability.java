package dev.handbook.reliability;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

/** Teaching model ONLY: use a DB UNIQUE constraint + local transaction for durability. */
public final class Reliability {
  private Reliability() {}
  public static final class Inbox {
    private final ConcurrentHashMap<String,String> hashes=new ConcurrentHashMap<>();
    public boolean accept(String id,String hash) {
      Objects.requireNonNull(id); Objects.requireNonNull(hash);
      String old=hashes.putIfAbsent(id,hash);
      if(old!=null && !old.equals(hash)) throw new IllegalArgumentException("conflicting event");
      return old==null;
    }
    public int size(){return hashes.size();}
  }
  public static final class TransientFailure extends RuntimeException {
    public TransientFailure(String message){super(message);}
  }
  public static <T> T retry(Supplier<T> work,int attempts) {
    if(attempts<1)throw new IllegalArgumentException("attempts");
    for(int n=1;;n++)try{return work.get();}
      catch(TransientFailure e){if(n>=attempts)throw e;}
    // A real service must add bounded backoff, jitter and an end-to-end deadline.
  }
  public static final class Bulkhead {
    private final Semaphore permits;
    public Bulkhead(int concurrency){if(concurrency<1)throw new IllegalArgumentException();permits=new Semaphore(concurrency);}
    public <T> T invoke(Supplier<T> work) {
      if(!permits.tryAcquire())throw new IllegalStateException("bulkhead full");
      try{return work.get();}finally{permits.release();}
    }
    public int free(){return permits.availablePermits();}
  }
}

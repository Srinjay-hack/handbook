package dev.handbook.reliability.bulkhead;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;
public final class Bulkhead {
  private final Semaphore permits;
  public Bulkhead(int concurrency){
    if(concurrency<1)throw new IllegalArgumentException();
    permits=new Semaphore(concurrency);
  }
  public <T> T invoke(Supplier<T> task){
    if(!permits.tryAcquire())throw new IllegalStateException("bulkhead full");
    try{return task.get();}finally{permits.release();}
  }
  public int free(){return permits.availablePermits();}
}
package dev.handbook.design.scheduler;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q253: standalone, single-JVM learning model. */
public final class SchedulerDesign {
  private SchedulerDesign() {}

public static final class JobScheduler implements AutoCloseable {
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService workers=Executors.newCachedThreadPool();
    private final Map<String,ScheduledFuture<?>> jobs=new ConcurrentHashMap<>();
    public void schedule(String id,Runnable work,Duration delay,Duration timeout) {
      if(delay.isNegative()||timeout.isNegative()||timeout.isZero())throw new IllegalArgumentException();
      if(jobs.containsKey(id))throw new IllegalArgumentException("duplicate id");
      ScheduledFuture<?> scheduled=timer.schedule(()->{
        Future<?> running=workers.submit(work);
        try{running.get(timeout.toNanos(),TimeUnit.NANOSECONDS);}
        catch(TimeoutException e){running.cancel(true);}
        catch(ExecutionException e){/* report to durable error store in production */}
        catch(InterruptedException e){running.cancel(true);Thread.currentThread().interrupt();}
        finally{jobs.remove(id);}
      },delay.toNanos(),TimeUnit.NANOSECONDS);
      ScheduledFuture<?> previous=jobs.putIfAbsent(id,scheduled);
      if(previous!=null){scheduled.cancel(false);throw new IllegalArgumentException("duplicate id");}
    }
    public int pending(){return jobs.size();}
    public void close(){timer.shutdownNow();workers.shutdownNow();}
  }
}

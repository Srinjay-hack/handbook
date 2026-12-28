package dev.handbook.design.scheduler;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

/**
 * Q253: single-JVM scheduler with a bounded timeout per dispatched job.
 * Scheduling is non-blocking: the timer thread never waits on user work.
 * An interrupted job is removed only when its Runnable actually returns.
 * This is not a durable scheduler or a distributed lease/fencing service.
 */
public final class SchedulerDesign {
  private SchedulerDesign() {}

  public static final class JobScheduler implements AutoCloseable {
    private final Object lock = new Object();
    private final Set<String> activeIds = new HashSet<>();
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();
    private final ExecutorService workers = Executors.newCachedThreadPool();
    private boolean closed;

    public void schedule(String id,Runnable work,Duration delay,Duration timeout) {
      if (id==null||id.isBlank()||work==null||delay==null||timeout==null
          ||delay.isNegative()||timeout.isZero()||timeout.isNegative())
        throw new IllegalArgumentException("invalid job, delay or timeout");

      synchronized (lock) {
        if (closed) throw new RejectedExecutionException("scheduler closed");
        if (!activeIds.add(id)) throw new IllegalArgumentException("duplicate id");
        try {
          timer.schedule(() -> dispatch(id,work,timeout), delay.toNanos(), TimeUnit.NANOSECONDS);
        } catch (RuntimeException ex) {
          activeIds.remove(id);
          throw ex;
        }
      }
    }

    private void dispatch(String id,Runnable work,Duration timeout) {
      try {
        Future<?> task = workers.submit(() -> {
          try { work.run(); }
          finally { release(id); }
        });
        // Timer dispatch remains available for other jobs while this one executes.
        timer.schedule(() -> task.cancel(true),timeout.toNanos(),TimeUnit.NANOSECONDS);
      } catch (RuntimeException ex) {
        release(id);
        // A production system would persist and report this scheduling error.
      }
    }

    private void release(String id) {
      synchronized (lock) { activeIds.remove(id); }
    }

    public int pending() {
      synchronized (lock) { return activeIds.size(); }
    }

    @Override public void close() {
      synchronized (lock) { closed=true; }
      timer.shutdownNow();
      workers.shutdownNow();
    }
  }
}

package dev.handbook.design.quota;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q254: standalone, single-JVM learning model. */
public final class ReadQuotaDesign {
  private ReadQuotaDesign() {}

public static final class ReadQuota {
    private final Semaphore slots;
    public ReadQuota(int maximum){if(maximum<1)throw new IllegalArgumentException();slots=new Semaphore(maximum);}
    public <T> T read(Callable<T> query) throws Exception {
      if(!slots.tryAcquire())throw new RejectedExecutionException("read quota exceeded");
      try{return query.call();}finally{slots.release();}
    }
    public int available(){return slots.availablePermits();}
  }
}

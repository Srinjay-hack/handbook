package dev.handbook.reliability.retry;
import java.util.function.Supplier;
/** Teaching example with no delay; production requires jitter, deadlines and telemetry. */
public final class RetryPolicy {
  private RetryPolicy(){}
  public static <T> T execute(Supplier<T> work,int attempts){
    if(attempts<1)throw new IllegalArgumentException("attempts");
    for(int n=1;;n++)try{return work.get();}
    catch(TransientFailure e){if(n>=attempts)throw e;}
  }
}
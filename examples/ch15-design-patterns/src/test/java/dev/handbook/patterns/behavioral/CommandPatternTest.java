package dev.handbook.patterns.behavioral;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CommandPatternTest {
 @Test void executesOncePerIdWithinJvm(){
  var executor=new CommandPattern.Executor();var calls=new AtomicInteger();
  var command=new CommandPattern.SubmitInvoice("INV",calls::incrementAndGet);
  assertTrue(executor.dispatch(command));assertFalse(executor.dispatch(command));assertEquals(1,calls.get());
 }
 @Test void failedCommandCanRetry(){
  var executor=new CommandPattern.Executor();var calls=new AtomicInteger();
  var failing=new CommandPattern.SubmitInvoice("I",()->{calls.incrementAndGet();throw new IllegalStateException();});
  assertThrows(IllegalStateException.class,()->executor.dispatch(failing));
  assertTrue(executor.dispatch(new CommandPattern.SubmitInvoice("I",calls::incrementAndGet)));
  assertEquals(2,calls.get());
 }
}
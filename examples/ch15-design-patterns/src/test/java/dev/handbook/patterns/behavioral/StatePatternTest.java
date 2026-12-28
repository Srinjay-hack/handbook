package dev.handbook.patterns.behavioral;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StatePatternTest {
 @Test void followsAllowedStateGraph(){
  var invoice=new StatePattern.InvoiceWorkflow();invoice.move(StatePattern.Status.SUBMITTED);invoice.move(StatePattern.Status.ACCEPTED);
  assertEquals(StatePattern.Status.ACCEPTED,invoice.status());
 }
 @Test void rejectsSkippingAndTerminalChanges(){
  var invoice=new StatePattern.InvoiceWorkflow();
  assertThrows(IllegalStateException.class,()->invoice.move(StatePattern.Status.ACCEPTED));
  invoice.move(StatePattern.Status.SUBMITTED);invoice.move(StatePattern.Status.REJECTED);
  assertThrows(IllegalStateException.class,()->invoice.move(StatePattern.Status.SUBMITTED));
 }
}
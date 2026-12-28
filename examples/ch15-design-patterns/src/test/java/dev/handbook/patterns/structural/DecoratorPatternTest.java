package dev.handbook.patterns.structural;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DecoratorPatternTest{
 @Test void addsAuditWithoutChangingResult(){
  var audit=new ArrayList<String>();
  DecoratorPattern.Sender s=new DecoratorPattern.AuditedSender(new DecoratorPattern.BasicSender(),audit);
  assertEquals("sent:INV1",s.send("INV1"));assertEquals(List.of("INV1"),audit);
 }
 @Test void doesNotRecordFailure(){
  var audit=new ArrayList<String>();
  var s=new DecoratorPattern.AuditedSender(id->{throw new IllegalStateException();},audit);
  assertThrows(IllegalStateException.class,()->s.send("X"));assertTrue(audit.isEmpty());
 }
}
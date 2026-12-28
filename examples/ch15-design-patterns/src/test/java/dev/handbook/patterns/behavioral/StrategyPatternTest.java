package dev.handbook.patterns.behavioral;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class StrategyPatternTest {
 @Test void delegatesToSelectedPolicy(){
  var service=new StrategyPattern.PaymentService(Map.of("card",new StrategyPattern.Card(),"upi",new StrategyPattern.Upi()));
  assertEquals("CARD:P1",service.process("card",new StrategyPattern.Payment("P1",100)));
  assertEquals("UPI:P1",service.process("upi",new StrategyPattern.Payment("P1",100)));
 }
 @Test void unknownStrategyRejected(){
  var service=new StrategyPattern.PaymentService(Map.of());
  assertThrows(IllegalArgumentException.class,()->service.process("crypto",new StrategyPattern.Payment("P1",1)));
 }
}
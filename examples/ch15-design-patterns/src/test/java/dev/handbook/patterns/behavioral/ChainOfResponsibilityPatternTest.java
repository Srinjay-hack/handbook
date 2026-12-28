package dev.handbook.patterns.behavioral;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ChainOfResponsibilityPatternTest{
 @Test void processesThroughPolicies(){
  ChainOfResponsibilityPattern.Handler chain=new ChainOfResponsibilityPattern.AuthHandler(
    new ChainOfResponsibilityPattern.TenantHandler(new ChainOfResponsibilityPattern.TerminalHandler()));
  assertEquals("accepted:INV",chain.handle(new ChainOfResponsibilityPattern.Request("A","A","INV")));
 }
 @Test void rejectsUnauthorizedRequest(){
  var chain=new ChainOfResponsibilityPattern.AuthHandler(
    new ChainOfResponsibilityPattern.TenantHandler(new ChainOfResponsibilityPattern.TerminalHandler()));
  assertThrows(SecurityException.class,()->chain.handle(new ChainOfResponsibilityPattern.Request("A","B","INV")));
  assertThrows(SecurityException.class,()->chain.handle(new ChainOfResponsibilityPattern.Request("","A","INV")));
 }
}
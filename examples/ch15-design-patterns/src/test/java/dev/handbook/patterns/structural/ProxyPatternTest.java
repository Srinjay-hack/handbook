package dev.handbook.patterns.structural;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ProxyPatternTest {
 @Test void allowsAuthorizedTenant(){
  var reader=new ProxyPattern.ProtectedReader((t,id)->t+":"+id,(p,t)->p.equals(t),"A");
  assertEquals("A:1",reader.find("A","1"));
 }
 @Test void rejectsBeforeCallingDelegate(){
  var count=new AtomicInteger();
  var reader=new ProxyPattern.ProtectedReader((t,id)->{count.incrementAndGet();return id;},(p,t)->false,"A");
  assertThrows(SecurityException.class,()->reader.find("B","9"));assertEquals(0,count.get());
 }
}
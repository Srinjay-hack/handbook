package dev.handbook.patterns.creational;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AbstractFactoryPatternTest{
 @Test void correctFamiliesArePaired(){
  assertEquals("IN:1",AbstractFactoryPattern.process(new AbstractFactoryPattern.IndiaFactory(),"IN-123","1"));
  assertEquals("EU:2",AbstractFactoryPattern.process(new AbstractFactoryPattern.EuropeFactory(),"EU-42","2"));
 }
 @Test void mixingCountryPayloadRejected(){assertThrows(IllegalArgumentException.class,()->AbstractFactoryPattern.process(new AbstractFactoryPattern.IndiaFactory(),"EU-123","3"));}
}
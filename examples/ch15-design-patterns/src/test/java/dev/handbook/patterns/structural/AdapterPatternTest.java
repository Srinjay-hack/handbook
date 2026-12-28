package dev.handbook.patterns.structural;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AdapterPatternTest{
 @Test void translatesInterfaceAndCountryCode(){
  AdapterPattern.GovernmentGateway gateway=new AdapterPattern.IndiaGatewayAdapter(new AdapterPattern.LegacyGovernmentClient());
  assertEquals("legacy-91-I001",gateway.submit("I001"));
 }
 @Test void validationFailsBeforeIntegration(){assertThrows(IllegalArgumentException.class,()->new AdapterPattern.IndiaGatewayAdapter(new AdapterPattern.LegacyGovernmentClient()).submit(" "));}
}
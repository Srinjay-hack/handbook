package dev.handbook.patterns.structural;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class FacadePatternTest{
 @Test void successfulCheckoutCoordinatesThreeServices(){
  var steps=new ArrayList<String>();
  var facade=new FacadePattern.CheckoutFacade(sku->{steps.add("reserve");return true;},
   id->{steps.add("pay");return true;},id->steps.add("confirm"),sku->steps.add("release"));
  assertTrue(facade.checkout("O1","SKU"));assertEquals(List.of("reserve","pay","confirm"),steps);
 }
 @Test void definiteDeclineReleasesStock(){
  var steps=new ArrayList<String>();
  var facade=new FacadePattern.CheckoutFacade(sku->true,id->false,id->fail("should not confirm"),sku->steps.add("release"));
  assertFalse(facade.checkout("O1","SKU"));assertEquals(List.of("release"),steps);
 }
}
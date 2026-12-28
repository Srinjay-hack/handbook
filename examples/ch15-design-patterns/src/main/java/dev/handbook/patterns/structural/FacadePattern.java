package dev.handbook.patterns.structural;
import java.util.Objects;
/** Coordinates a checkout use case behind one facade; does not guarantee distributed atomicity. */
public final class FacadePattern{
 private FacadePattern(){}
 public interface Inventory{boolean reserve(String sku);}
 public interface Payments{boolean authorize(String orderId);}
 public interface Orders{void confirm(String orderId);}
 public interface Releases{void release(String sku);}
 public static final class CheckoutFacade{
  private final Inventory inventory;private final Payments payments;private final Orders orders;private final Releases releases;
  public CheckoutFacade(Inventory i,Payments p,Orders o,Releases r){
   inventory=Objects.requireNonNull(i);payments=Objects.requireNonNull(p);
   orders=Objects.requireNonNull(o);releases=Objects.requireNonNull(r);
  }
  public boolean checkout(String orderId,String sku){
   if(!inventory.reserve(sku))return false;
   try{
    if(!payments.authorize(orderId)){releases.release(sku);return false;}
    orders.confirm(orderId);return true;
   }catch(RuntimeException error){
    // Only safe if failure is definitive. Ambiguous external payments require reconciliation.
    throw error;
   }
  }
 }
}
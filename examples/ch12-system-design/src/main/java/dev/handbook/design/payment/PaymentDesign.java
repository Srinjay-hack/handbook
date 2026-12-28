package dev.handbook.design.payment;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q249: standalone, single-JVM learning model. */
public final class PaymentDesign {
  private PaymentDesign() {}

public record Payment(String requestId,long cents) {}
  public record Receipt(String provider,String reference) {}
  public interface PaymentStrategy { Receipt charge(Payment payment); }
  public static final class PaymentRegistry {
    private final Map<String,PaymentStrategy> providers;
    public PaymentRegistry(Map<String,PaymentStrategy> providers){this.providers=Map.copyOf(providers);}
    public Receipt pay(String provider,Payment payment) {
      if(payment.cents()<=0||payment.requestId().isBlank())throw new IllegalArgumentException();
      PaymentStrategy strategy=providers.get(provider);
      if(strategy==null)throw new IllegalArgumentException("unknown provider");
      return strategy.charge(payment);
    }
  }
}

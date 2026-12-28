package dev.handbook.patterns.behavioral;
import java.util.*;
/** Select payment policy by explicit type without a conditional-heavy orchestrator. */
public final class StrategyPattern{
 private StrategyPattern(){}
 public record Payment(String id,long amountMinor){
  public Payment{if(id==null||id.isBlank()||amountMinor<=0)throw new IllegalArgumentException();}
 }
 public interface PaymentStrategy{String pay(Payment payment);}
 public static final class Card implements PaymentStrategy{
  public String pay(Payment payment){return "CARD:"+payment.id();}
 }
 public static final class Upi implements PaymentStrategy{
  public String pay(Payment payment){return "UPI:"+payment.id();}
 }
 public static final class PaymentService{
  private final Map<String,PaymentStrategy> strategies;
  public PaymentService(Map<String,PaymentStrategy> strategies){this.strategies=Map.copyOf(strategies);}
  public String process(String type,Payment payment){
   PaymentStrategy strategy=strategies.get(type);
   if(strategy==null)throw new IllegalArgumentException("unsupported payment");
   return strategy.pay(payment);
  }
 }
}
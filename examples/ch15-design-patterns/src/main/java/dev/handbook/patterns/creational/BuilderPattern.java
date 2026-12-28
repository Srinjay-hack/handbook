package dev.handbook.patterns.creational;
import java.util.*;
/** Immutable invoice snapshot with validated builder; amounts are in minor units. */
public final class BuilderPattern {
 private BuilderPattern(){}
 public record Invoice(String id,String currency,List<Long> lineAmounts){
  public Invoice {
   if(id==null||id.isBlank()||currency==null||currency.isBlank())throw new IllegalArgumentException("identity");
   lineAmounts=List.copyOf(lineAmounts);
   if(lineAmounts.isEmpty()||lineAmounts.stream().anyMatch(x->x==null||x<=0))throw new IllegalArgumentException("amounts");
  }
  public long totalMinor(){long sum=0;for(long x:lineAmounts)sum=Math.addExact(sum,x);return sum;}
 }
 public static final class InvoiceBuilder{
  private String id,currency="INR";
  private final List<Long> lines=new ArrayList<>();
  public InvoiceBuilder id(String v){id=v;return this;}
  public InvoiceBuilder currency(String v){currency=v;return this;}
  public InvoiceBuilder addLine(long amount){lines.add(amount);return this;}
  public Invoice build(){return new Invoice(id,currency,lines);}
 }
}
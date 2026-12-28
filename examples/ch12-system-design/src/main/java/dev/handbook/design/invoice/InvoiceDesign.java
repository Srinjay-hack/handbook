package dev.handbook.design.invoice;

import java.util.*;

/** Q260: explicit state transition graph, single-JVM reference only. */
public final class InvoiceDesign {
  private InvoiceDesign() {}

  public enum InvoiceStatus { ACCEPTED, SUBMITTED, CONFIRMED, FAILED }
  public record Audit(String invoiceId,InvoiceStatus status) {}

  public static final class InvoicePipeline {
    private static final Map<InvoiceStatus,Set<InvoiceStatus>> ALLOWED=Map.of(
        InvoiceStatus.ACCEPTED,EnumSet.of(InvoiceStatus.SUBMITTED,InvoiceStatus.FAILED),
        InvoiceStatus.SUBMITTED,EnumSet.of(InvoiceStatus.CONFIRMED,InvoiceStatus.FAILED),
        InvoiceStatus.CONFIRMED,EnumSet.noneOf(InvoiceStatus.class),
        InvoiceStatus.FAILED,EnumSet.noneOf(InvoiceStatus.class));
    private final Map<String,InvoiceStatus> state=new HashMap<>();
    private final List<Audit> audit=new ArrayList<>();
    public synchronized boolean accept(String key) {
      if(key==null||key.isBlank())throw new IllegalArgumentException("invoice key");
      if(state.containsKey(key))return false;
      state.put(key,InvoiceStatus.ACCEPTED);
      audit.add(new Audit(key,InvoiceStatus.ACCEPTED));
      return true;
    }
    public synchronized void transition(String key,InvoiceStatus next) {
      Objects.requireNonNull(next,"status");
      InvoiceStatus old=state.get(key);
      if(old==null)throw new IllegalArgumentException("unknown invoice");
      if(!ALLOWED.get(old).contains(next))
        throw new IllegalStateException("invalid transition: "+old+" -> "+next);
      state.put(key,next);
      audit.add(new Audit(key,next));
    }
    public synchronized List<Audit> history(){return List.copyOf(audit);}
  }
}

package dev.handbook.design.invoice;

import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;

/** Q260: standalone, single-JVM learning model. */
public final class InvoiceDesign {
  private InvoiceDesign() {}

public enum InvoiceStatus { ACCEPTED, SUBMITTED, CONFIRMED, FAILED }
  public record Audit(String invoiceId,InvoiceStatus status){}
  public static final class InvoicePipeline {
    private final Map<String,InvoiceStatus> state=new HashMap<>();
    private final List<Audit> audit=new ArrayList<>();
    public synchronized boolean accept(String key){
      if(state.containsKey(key))return false;
      state.put(key,InvoiceStatus.ACCEPTED);audit.add(new Audit(key,InvoiceStatus.ACCEPTED));return true;
    }
    public synchronized void transition(String key,InvoiceStatus status){
      InvoiceStatus old=state.get(key);if(old==null)throw new IllegalArgumentException("unknown");
      if(old==InvoiceStatus.CONFIRMED||old==InvoiceStatus.FAILED)throw new IllegalStateException("terminal");
      if(status.ordinal()<old.ordinal())throw new IllegalArgumentException("regression");
      state.put(key,status);audit.add(new Audit(key,status));
    }
    public synchronized List<Audit> history(){return List.copyOf(audit);}
  }
}

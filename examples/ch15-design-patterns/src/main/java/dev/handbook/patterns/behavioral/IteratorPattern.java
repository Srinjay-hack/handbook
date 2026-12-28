package dev.handbook.patterns.behavioral;
import java.util.*;
/** A snapshot iterator avoids exposing a mutable backing list. */
public final class IteratorPattern{
 private IteratorPattern(){}
 public record Invoice(String id,long amountMinor){}
 public static final class InvoiceBatch implements Iterable<Invoice>{
  private final List<Invoice> snapshot;
  public InvoiceBatch(Collection<Invoice> invoices){snapshot=List.copyOf(invoices);}
  public Iterator<Invoice> iterator(){return snapshot.iterator();}
  public int size(){return snapshot.size();}
 }
}
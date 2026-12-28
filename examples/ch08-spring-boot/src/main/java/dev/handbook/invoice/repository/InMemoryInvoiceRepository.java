package dev.handbook.invoice.repository;
import dev.handbook.invoice.api.InvoiceResponse;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
/** Demonstration only: no ACID durability or cross-process uniqueness. */
@Repository
public class InMemoryInvoiceRepository implements InvoiceRepository {
  private final Map<String,InvoiceResponse> invoices=new ConcurrentHashMap<>();
  @Override public boolean saveIfAbsent(InvoiceResponse invoice){
    return invoices.putIfAbsent(invoice.id(),invoice)==null;
  }
  @Override public Optional<InvoiceResponse> find(String id){return Optional.ofNullable(invoices.get(id));}
}
package dev.handbook.invoice.repository;
import dev.handbook.invoice.api.InvoiceResponse;
import java.util.Optional;
public interface InvoiceRepository {
  boolean saveIfAbsent(InvoiceResponse invoice);
  Optional<InvoiceResponse> find(String id);
}
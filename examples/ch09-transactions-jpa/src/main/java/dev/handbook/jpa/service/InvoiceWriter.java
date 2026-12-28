package dev.handbook.jpa.service;
import dev.handbook.jpa.entity.Invoice;
import dev.handbook.jpa.repository.InvoiceRepository;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** Short transaction unit with constructor-injected repository. */
@Service
public class InvoiceWriter {
  private final InvoiceRepository invoices;
  public InvoiceWriter(InvoiceRepository invoices){this.invoices=invoices;}
  @Transactional
  public void changeStatus(String id,String status){
    Invoice invoice=invoices.findById(id).orElseThrow();
    invoice.setStatus(status); // dirty checking persists on flush/commit
  }
  @Transactional
  public void writeThenFail(String id){
    invoices.saveAndFlush(new Invoice(id,"NEW"));
    throw new IllegalStateException("force rollback");
  }
  @Transactional(rollbackFor=IOException.class)
  public void checkedRollback(String id) throws IOException {
    invoices.saveAndFlush(new Invoice(id,"NEW"));
    throw new IOException("force checked rollback");
  }
}
package dev.handbook.jpa.service;
import dev.handbook.jpa.entity.*;
import dev.handbook.jpa.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** Single DB transaction: invoice and outbox are committed or rolled back together. */
@Service
public class InvoiceSubmissionService {
  private final InvoiceRepository invoices;
  private final OutboxRepository events;
  public InvoiceSubmissionService(InvoiceRepository invoices,OutboxRepository events){
    this.invoices=invoices;this.events=events;
  }
  @Transactional
  public void accept(String id, boolean failAfterWrite) {
    invoices.saveAndFlush(new Invoice(id,"ACCEPTED"));
    events.saveAndFlush(new OutboxEvent("created:"+id,id,"CREATED"));
    if(failAfterWrite)throw new IllegalStateException("simulate failure before commit");
  }
}
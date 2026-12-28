package dev.handbook.invoice.service;
import dev.handbook.invoice.api.*;
import dev.handbook.invoice.config.InvoiceSettings;
import dev.handbook.invoice.domain.DuplicateInvoiceException;
import dev.handbook.invoice.repository.InvoiceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
/** Constructor-injected abstraction: DIP and SRP. */
@Service
public class InvoiceService {
  private final InvoiceRepository repository;
  private final InvoiceSettings settings;
  public InvoiceService(InvoiceRepository repository,InvoiceSettings settings){
    this.repository=repository;this.settings=settings;
  }
  @PostConstruct void initialized(){System.out.println("InvoiceService initialized");}
  public InvoiceResponse create(CreateInvoice request){
    var invoice=new InvoiceResponse(request.id(),"ACCEPTED",settings.defaultCurrency());
    if(!repository.saveIfAbsent(invoice))throw new DuplicateInvoiceException();
    return invoice;
  }
}
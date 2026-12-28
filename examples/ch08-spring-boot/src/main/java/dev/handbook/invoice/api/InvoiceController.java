package dev.handbook.invoice.api;
import dev.handbook.invoice.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
  private final InvoiceService service;
  public InvoiceController(InvoiceService service){this.service=service;}
  @PostMapping
  public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody CreateInvoice request){
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }
}
package dev.handbook.invoice.api;
import dev.handbook.invoice.domain.DuplicateInvoiceException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(DuplicateInvoiceException.class)
  public ResponseEntity<ProblemDetail> duplicate(DuplicateInvoiceException ex){
    var p=ProblemDetail.forStatus(HttpStatus.CONFLICT);
    p.setTitle("Invoice already exists");
    p.setDetail("An invoice with this ID has already been submitted");
    p.setProperty("code","DUPLICATE_INVOICE");
    return ResponseEntity.status(HttpStatus.CONFLICT).body(p);
  }
}
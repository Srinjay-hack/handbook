package dev.handbook.invoice.domain;
public final class DuplicateInvoiceException extends RuntimeException {
  public DuplicateInvoiceException(){super("Invoice already exists");}
}
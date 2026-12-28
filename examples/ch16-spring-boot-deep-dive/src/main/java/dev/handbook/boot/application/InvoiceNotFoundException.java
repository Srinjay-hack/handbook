package dev.handbook.boot.application;

public final class InvoiceNotFoundException extends RuntimeException {
    public InvoiceNotFoundException(String id) {
        super("Invoice not found: " + id);
    }
}
package dev.handbook.boot.application;

public final class DuplicateInvoiceException extends RuntimeException {
    public DuplicateInvoiceException(String id) {
        super("Invoice already exists: " + id);
    }
}
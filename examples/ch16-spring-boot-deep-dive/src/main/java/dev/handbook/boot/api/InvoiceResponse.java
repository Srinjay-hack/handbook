package dev.handbook.boot.api;

public record InvoiceResponse(
    String id,
    long amountMinor,
    String status,
    long version
) {}

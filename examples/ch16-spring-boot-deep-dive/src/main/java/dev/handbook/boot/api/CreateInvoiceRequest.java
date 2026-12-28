package dev.handbook.boot.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateInvoiceRequest(
    @NotBlank String id,
    @Positive long amountMinor
) {}

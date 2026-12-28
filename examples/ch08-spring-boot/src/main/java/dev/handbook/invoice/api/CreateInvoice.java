package dev.handbook.invoice.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
public record CreateInvoice(@NotBlank String id,@Positive long amount) {}
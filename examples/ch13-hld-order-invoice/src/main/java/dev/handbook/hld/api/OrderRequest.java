package dev.handbook.hld.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
public record OrderRequest(@NotBlank String tenantId,@NotBlank String orderId,
                           @NotBlank String idempotencyKey,@Positive long amountMinor) {}
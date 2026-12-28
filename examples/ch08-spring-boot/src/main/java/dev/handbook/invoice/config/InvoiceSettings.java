package dev.handbook.invoice.config;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="invoice")
public record InvoiceSettings(String defaultCurrency,Duration gatewayTimeout) {}
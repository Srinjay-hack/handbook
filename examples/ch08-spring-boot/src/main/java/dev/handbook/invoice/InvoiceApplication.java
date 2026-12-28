package dev.handbook.invoice;

import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
@EnableConfigurationProperties(InvoiceApplication.InvoiceSettings.class)
public class InvoiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(InvoiceApplication.class, args);
    }

    @ConfigurationProperties(prefix = "invoice")
    public record InvoiceSettings(String defaultCurrency, Duration gatewayTimeout) {}

    public record CreateInvoice(@NotBlank String id, @Positive long amount) {}
    public record InvoiceResponse(String id, String status, String currency) {}

    @Service
    static class InvoiceService {
        private final Map<String, InvoiceResponse> invoices = new ConcurrentHashMap<>();
        private final InvoiceSettings settings;

        InvoiceService(InvoiceSettings settings) { this.settings = settings; }

        @PostConstruct
        void initialized() { System.out.println("InvoiceService initialized"); }

        InvoiceResponse create(CreateInvoice request) {
            InvoiceResponse invoice = new InvoiceResponse(request.id(), "ACCEPTED",
                    settings.defaultCurrency());
            if (invoices.putIfAbsent(request.id(), invoice) != null)
                throw new DuplicateInvoiceException();
            return invoice;
        }
    }

    static class DuplicateInvoiceException extends RuntimeException {}

    @RestController
    @RequestMapping("/api/invoices")
    static class InvoiceController {
        private final InvoiceService service;

        InvoiceController(InvoiceService service) { this.service = service; }

        @PostMapping
        ResponseEntity<InvoiceResponse> create(@Valid @RequestBody CreateInvoice request) {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
        }
    }

    @RestControllerAdvice
    static class ErrorHandler {
        @ExceptionHandler(DuplicateInvoiceException.class)
        ResponseEntity<ProblemDetail> duplicate() {
            ProblemDetail p = ProblemDetail.forStatus(HttpStatus.CONFLICT);
            p.setTitle("Invoice already exists");
            p.setDetail("An invoice with this ID has already been submitted");
            p.setProperty("code", "DUPLICATE_INVOICE");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(p);
        }
    }

    @org.springframework.stereotype.Component
    static class ReadyLogger {
        @EventListener(ApplicationReadyEvent.class)
        void ready() { System.out.println("ApplicationReadyEvent received"); }
    }
}

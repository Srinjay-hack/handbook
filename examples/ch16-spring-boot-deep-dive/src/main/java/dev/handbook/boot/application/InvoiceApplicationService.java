package dev.handbook.boot.application;

import dev.handbook.boot.api.CreateInvoiceRequest;
import dev.handbook.boot.api.InvoiceResponse;
import dev.handbook.boot.config.InvoiceSettings;
import dev.handbook.boot.persistence.InvoiceEntity;
import dev.handbook.boot.persistence.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceApplicationService {
    private final InvoiceRepository repository;
    private final InvoiceSettings settings;

    public InvoiceApplicationService(InvoiceRepository repository, InvoiceSettings settings) {
        this.repository = repository;
        this.settings = settings;
    }

    @Transactional
    public InvoiceResponse create(CreateInvoiceRequest request) {
        String id = settings.prefix() + request.id();
        // Friendly duplicate detection only; the DB primary key is authoritative
        // under concurrent writers. Production code should classify race failures.
        if (repository.existsById(id)) {
            throw new DuplicateInvoiceException(id);
        }
        InvoiceEntity saved = repository.saveAndFlush(new InvoiceEntity(id, request.amountMinor()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse find(String id) {
        return repository.findById(id)
            .map(InvoiceApplicationService::toResponse)
            .orElseThrow(() -> new InvoiceNotFoundException(id));
    }

    private static InvoiceResponse toResponse(InvoiceEntity invoice) {
        return new InvoiceResponse(
            invoice.getId(),
            invoice.getAmountMinor(),
            invoice.getStatus().name(),
            invoice.getVersion()
        );
    }
}
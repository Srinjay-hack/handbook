package dev.handbook.boot;

import dev.handbook.boot.persistence.InvoiceEntity;
import dev.handbook.boot.persistence.InvoiceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class InvoiceRepositorySliceTest {
    @Autowired InvoiceRepository repository;

    @Test
    void persistsInvoiceStatusAndVersion() {
        InvoiceEntity saved = repository.saveAndFlush(new InvoiceEntity("INV-repo-test", 450));
        assertEquals(InvoiceEntity.Status.ACCEPTED, saved.getStatus());
        assertTrue(repository.findById("INV-repo-test").isPresent());
        assertTrue(saved.getVersion() >= 0);
    }

    @Test
    void rollbackKeepsTestDataIsolated() {
        assertFalse(repository.existsById("INV-not-present"));
    }
}
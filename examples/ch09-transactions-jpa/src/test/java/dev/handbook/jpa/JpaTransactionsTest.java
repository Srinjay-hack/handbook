package dev.handbook.jpa;

import jakarta.persistence.EntityManager;
import dev.handbook.jpa.entity.*;
import dev.handbook.jpa.repository.*;
import dev.handbook.jpa.service.InvoiceWriter;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.io.IOException;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class JpaTransactionsTest {
    @Autowired InvoiceRepository invoices;
    @Autowired IdempotencyRepository idempotency;
    @Autowired InvoiceWriter writer;
    @Autowired EntityManager entityManager;

    @Test
    void uncheckedFailureRollsBackEvenAfterFlush() {
        assertThatThrownBy(() -> writer.writeThenFail("ROLLBACK-A"))
                .isInstanceOf(IllegalStateException.class);
        assertThat(invoices.findById("ROLLBACK-A")).isEmpty();
    }

    @Test
    void checkedFailureRollsBackWhenConfigured() {
        assertThatThrownBy(() -> writer.checkedRollback("ROLLBACK-B"))
                .isInstanceOf(IOException.class);
        assertThat(invoices.findById("ROLLBACK-B")).isEmpty();
    }

    @Test
    void managedEntityDirtyCheckingPersistsStatus() {
        invoices.saveAndFlush(new Invoice("DIRTY-A","NEW"));
        writer.changeStatus("DIRTY-A","SENT");
        assertThat(invoices.findById("DIRTY-A").orElseThrow().getStatus()).isEqualTo("SENT");
    }

    @Test
    void databaseUniqueConstraintRejectsDuplicateRequestKeys() {
        idempotency.saveAndFlush(new IdempotencyRecord("TENANT-A","KEY-A"));
        assertThatThrownBy(() ->
            idempotency.saveAndFlush(new IdempotencyRecord("TENANT-A","KEY-A")))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void staleDetachedVersionIsRejected() {
        Invoice original=invoices.saveAndFlush(new Invoice("LOCK-A","NEW"));
        entityManager.clear();
        Invoice stale=invoices.findById("LOCK-A").orElseThrow();
        entityManager.detach(stale);
        writer.changeStatus("LOCK-A","SENT");
        stale.setStatus("FAILED");
        assertThatThrownBy(() -> invoices.saveAndFlush(stale))
            .satisfies(e -> assertThat(e).isInstanceOfAny(
                ObjectOptimisticLockingFailureException.class,
                OptimisticLockException.class));
    }
}

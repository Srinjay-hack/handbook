package dev.handbook.jpa;
import dev.handbook.jpa.repository.*;
import dev.handbook.jpa.service.InvoiceSubmissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.*;
/** Test atomicity and constraint-enforced consistency in one local database. */
@SpringBootTest
class AcidTransactionTest {
  @Autowired InvoiceSubmissionService service;
  @Autowired InvoiceRepository invoices;
  @Autowired OutboxRepository outbox;

  @Test void commitsInvoiceAndEventTogether() {
    service.accept("ACID-SUCCESS",false);
    assertThat(invoices.existsById("ACID-SUCCESS")).isTrue();
    assertThat(outbox.existsById("created:ACID-SUCCESS")).isTrue();
  }

  @Test void failureRollsBackBothEvenIfFlushed() {
    assertThatThrownBy(()->service.accept("ACID-ROLLBACK",true))
       .isInstanceOf(IllegalStateException.class);
    assertThat(invoices.existsById("ACID-ROLLBACK")).isFalse();
    assertThat(outbox.existsById("created:ACID-ROLLBACK")).isFalse();
  }
}

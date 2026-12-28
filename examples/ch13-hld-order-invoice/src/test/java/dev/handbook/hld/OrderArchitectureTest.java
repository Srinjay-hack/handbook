package dev.handbook.hld;
import dev.handbook.hld.api.*;
import dev.handbook.hld.application.OrderApplicationService;
import dev.handbook.hld.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest
class OrderArchitectureTest {
  @Autowired OrderApplicationService service;
  @Autowired OrderJpaRepository orders;
  @Autowired InvoiceJpaRepository invoices;
  @Autowired OutboxJpaRepository outbox;

  @Test void commitsAllThreeTables() {
    var response=service.accept(new OrderRequest("T1","ORDER-101","REQ-101",1000));
    assertThat(response.state()).isEqualTo("ACCEPTED");
    assertThat(orders.existsById("ORDER-101")).isTrue();
    assertThat(invoices.existsById("INV:ORDER-101")).isTrue();
    assertThat(outbox.existsById("ORDER_ACCEPTED:ORDER-101")).isTrue();
  }

  @Test void injectedFailureRollsBackAllThreeTables() {
    assertThatThrownBy(() -> service.acceptThenFail(new OrderRequest("T1","ORDER-102","REQ-102",1000)))
      .isInstanceOf(IllegalStateException.class);
    assertThat(orders.existsById("ORDER-102")).isFalse();
    assertThat(invoices.existsById("INV:ORDER-102")).isFalse();
    assertThat(outbox.existsById("ORDER_ACCEPTED:ORDER-102")).isFalse();
  }

  @Test void duplicateTenantRequestKeyFailsDatabaseConstraint() {
    service.accept(new OrderRequest("T1","ORDER-103","REQ-103",1000));
    assertThatThrownBy(() -> service.accept(new OrderRequest("T1","ORDER-104","REQ-103",1000)))
      .isInstanceOf(DataIntegrityViolationException.class);
    assertThat(orders.existsById("ORDER-104")).isFalse();
    assertThat(invoices.existsById("INV:ORDER-104")).isFalse();
    assertThat(outbox.existsById("ORDER_ACCEPTED:ORDER-104")).isFalse();
  }
}
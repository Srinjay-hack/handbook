package dev.handbook.hld.persistence;
import dev.handbook.hld.domain.OrderAccepted;
import dev.handbook.hld.port.OrderPersistencePort;
import org.springframework.stereotype.Repository;
@Repository
public class JpaOrderPersistenceAdapter implements OrderPersistencePort {
  private final OrderJpaRepository orders;
  private final InvoiceJpaRepository invoices;
  private final OutboxJpaRepository outbox;
  public JpaOrderPersistenceAdapter(OrderJpaRepository orders,
      InvoiceJpaRepository invoices,OutboxJpaRepository outbox){
    this.orders=orders;this.invoices=invoices;this.outbox=outbox;
  }
  @Override public void persistAccepted(OrderAccepted c){
    orders.saveAndFlush(new OrderRow(c.orderId(),c.tenantId(),c.requestKey(),c.amountMinor()));
    invoices.saveAndFlush(new InvoiceRow(c.invoiceId(),c.orderId()));
    outbox.saveAndFlush(new OutboxRow(c.eventId(),c.orderId(),"ORDER_ACCEPTED"));
  }
}
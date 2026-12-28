package dev.handbook.hld.application;
import dev.handbook.hld.api.OrderRequest;
import dev.handbook.hld.api.OrderReceipt;
import dev.handbook.hld.domain.OrderAccepted;
import dev.handbook.hld.port.OrderPersistencePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
/** Application orchestration depends on a port, not directly on Hibernate. */
@Service
public class OrderApplicationService {
  private final OrderPersistencePort persistence;
  public OrderApplicationService(OrderPersistencePort persistence){this.persistence=persistence;}
  @Transactional
  public OrderReceipt accept(OrderRequest request){
    return persist(request,false);
  }
  /** Failure injection for a test; not called from another transactional method. */
  @Transactional
  public OrderReceipt acceptThenFail(OrderRequest request){
    return persist(request,true);
  }
  private OrderReceipt persist(OrderRequest req,boolean fail){
    var accepted=new OrderAccepted(req.tenantId(),req.orderId(),req.idempotencyKey(),
        req.amountMinor(),"INV:"+req.orderId(),"ORDER_ACCEPTED:"+req.orderId());
    persistence.persistAccepted(accepted);
    if(fail)throw new IllegalStateException("failure after inserts, before commit");
    return new OrderReceipt(accepted.orderId(),accepted.invoiceId(),"ACCEPTED");
  }
}
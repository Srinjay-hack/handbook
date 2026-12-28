package dev.handbook.hld.domain;
public record OrderAccepted(String tenantId,String orderId,String requestKey,
                            long amountMinor,String invoiceId,String eventId) {
  public OrderAccepted {
    if(tenantId==null||tenantId.isBlank()||orderId==null||orderId.isBlank()
        ||requestKey==null||requestKey.isBlank()||amountMinor<=0)
      throw new IllegalArgumentException("invalid order");
  }
}
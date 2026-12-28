package dev.handbook.hld.port;
import dev.handbook.hld.domain.OrderAccepted;
/** Atomic persistence of order + invoice + outbox event in one local DB. */
public interface OrderPersistencePort {
  void persistAccepted(OrderAccepted command);
}
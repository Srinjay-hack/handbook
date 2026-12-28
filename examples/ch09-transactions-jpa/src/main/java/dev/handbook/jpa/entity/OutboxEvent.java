package dev.handbook.jpa.entity;
import jakarta.persistence.*;
@Entity
@Table(name="outbox_events",uniqueConstraints=@UniqueConstraint(columnNames={"invoice_id","event_type"}))
public class OutboxEvent {
  @Id @Column(nullable=false) private String eventId;
  @Column(name="invoice_id",nullable=false) private String invoiceId;
  @Column(name="event_type",nullable=false) private String eventType;
  protected OutboxEvent(){}
  public OutboxEvent(String eventId,String invoiceId,String eventType){
    this.eventId=eventId;this.invoiceId=invoiceId;this.eventType=eventType;
  }
  public String getEventId(){return eventId;}
}
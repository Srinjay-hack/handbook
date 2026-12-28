package dev.handbook.hld.persistence;
import jakarta.persistence.*;
@Entity
@Table(name="outbox_events")
public class OutboxRow {
  @Id private String id;
  @Column(name="aggregate_id",nullable=false) private String aggregateId;
  @Column(nullable=false) private String type;
  protected OutboxRow(){}
  public OutboxRow(String id,String aggregateId,String type){
    this.id=id;this.aggregateId=aggregateId;this.type=type;
  }
}
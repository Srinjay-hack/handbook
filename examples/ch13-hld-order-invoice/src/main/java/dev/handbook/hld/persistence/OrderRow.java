package dev.handbook.hld.persistence;
import jakarta.persistence.*;
@Entity
@Table(name="orders",uniqueConstraints=@UniqueConstraint(
 name="uq_order_idempotency",columnNames={"tenant_id","request_key"}))
public class OrderRow {
  @Id private String id;
  @Column(name="tenant_id",nullable=false) private String tenantId;
  @Column(name="request_key",nullable=false) private String requestKey;
  @Column(nullable=false) private long amountMinor;
  @Column(nullable=false) private String state;
  protected OrderRow(){}
  public OrderRow(String id,String tenantId,String requestKey,long amountMinor){
    this.id=id;this.tenantId=tenantId;this.requestKey=requestKey;
    this.amountMinor=amountMinor;this.state="ACCEPTED";
  }
}
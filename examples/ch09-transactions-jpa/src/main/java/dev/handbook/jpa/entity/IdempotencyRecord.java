package dev.handbook.jpa.entity;
import jakarta.persistence.*;
@Entity
@Table(name="idempotency",uniqueConstraints=@UniqueConstraint(name="uq_tenant_request",columnNames={"tenant_id","request_key"}))
public class IdempotencyRecord {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(name="tenant_id",nullable=false) private String tenant;
  @Column(name="request_key",nullable=false) private String requestKey;
  protected IdempotencyRecord(){}
  public IdempotencyRecord(String tenant,String key){this.tenant=tenant;this.requestKey=key;}
}
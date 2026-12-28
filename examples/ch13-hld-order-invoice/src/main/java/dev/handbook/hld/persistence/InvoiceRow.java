package dev.handbook.hld.persistence;
import jakarta.persistence.*;
@Entity
@Table(name="invoices")
public class InvoiceRow {
  @Id private String id;
  @Column(name="order_id",nullable=false,unique=true) private String orderId;
  @Column(nullable=false) private String state;
  protected InvoiceRow(){}
  public InvoiceRow(String id,String orderId){this.id=id;this.orderId=orderId;state="PENDING";}
}
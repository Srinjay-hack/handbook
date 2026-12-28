package dev.handbook.jpa.entity;
import jakarta.persistence.*;
@Entity
@Table(name="invoices")
public class Invoice {
  @Id @Column(nullable=false) private String id;
  @Version private long version;
  @Column(nullable=false) private String status;
  protected Invoice(){}
  public Invoice(String id,String status){this.id=id;this.status=status;}
  public String getId(){return id;}
  public String getStatus(){return status;}
  public void setStatus(String status){this.status=status;}
}
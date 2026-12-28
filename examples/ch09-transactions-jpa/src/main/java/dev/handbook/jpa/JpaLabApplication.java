package dev.handbook.jpa;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication
public class JpaLabApplication {
    public static void main(String[] args) { SpringApplication.run(JpaLabApplication.class, args); }
}

@Entity
@Table(name="invoices")
class Invoice {
    @Id @Column(nullable=false) private String id;
    @Version private long version;
    @Column(nullable=false) private String status;
    protected Invoice() {}
    Invoice(String id, String status) { this.id=id; this.status=status; }
    public String getId(){return id;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}
}

@Entity
@Table(name="idempotency", uniqueConstraints=@UniqueConstraint(
    name="uq_tenant_request",columnNames={"tenant_id","request_key"}))
class IdempotencyRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="tenant_id",nullable=false) private String tenant;
    @Column(name="request_key",nullable=false) private String requestKey;
    protected IdempotencyRecord() {}
    IdempotencyRecord(String tenant,String key){this.tenant=tenant;this.requestKey=key;}
}

interface InvoiceRepository extends JpaRepository<Invoice,String> {}
interface IdempotencyRepository extends JpaRepository<IdempotencyRecord,Long> {}

@Service
class InvoiceWriter {
    private final InvoiceRepository invoices;
    InvoiceWriter(InvoiceRepository invoices){this.invoices=invoices;}

    @Transactional
    public void changeStatus(String id,String status){
        Invoice invoice=invoices.findById(id).orElseThrow(); // managed
        invoice.setStatus(status); // dirty checking at flush/commit
    }

    @Transactional
    public void writeThenFail(String id){
        invoices.saveAndFlush(new Invoice(id,"NEW"));
        throw new IllegalStateException("force rollback");
    }

    @Transactional(rollbackFor=java.io.IOException.class)
    public void checkedRollback(String id) throws java.io.IOException {
        invoices.saveAndFlush(new Invoice(id,"NEW"));
        throw new java.io.IOException("force checked rollback");
    }
}

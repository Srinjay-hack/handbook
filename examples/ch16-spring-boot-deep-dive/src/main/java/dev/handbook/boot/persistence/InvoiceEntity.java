package dev.handbook.boot.persistence;

import jakarta.persistence.*;

@Entity
@Table(name = "invoices")
public class InvoiceEntity {
    @Id
    private String id;

    @Column(nullable = false)
    private long amountMinor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Version
    private long version;

    protected InvoiceEntity() {} // Required by JPA.

    public InvoiceEntity(String id, long amountMinor) {
        this.id = id;
        this.amountMinor = amountMinor;
        this.status = Status.ACCEPTED;
    }

    public String getId() { return id; }
    public long getAmountMinor() { return amountMinor; }
    public Status getStatus() { return status; }
    public long getVersion() { return version; }

    public enum Status { ACCEPTED, SUBMITTED, REJECTED }
}
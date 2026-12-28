package dev.handbook.jpa.repository;
import dev.handbook.jpa.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceRepository extends JpaRepository<Invoice,String> {}
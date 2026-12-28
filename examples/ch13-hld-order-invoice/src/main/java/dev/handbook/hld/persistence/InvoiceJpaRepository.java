package dev.handbook.hld.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceJpaRepository extends JpaRepository<InvoiceRow,String> {}
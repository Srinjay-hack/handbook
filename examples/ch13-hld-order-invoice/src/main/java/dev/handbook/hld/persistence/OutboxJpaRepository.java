package dev.handbook.hld.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OutboxJpaRepository extends JpaRepository<OutboxRow,String> {}
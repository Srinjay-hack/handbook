package dev.handbook.jpa.repository;
import dev.handbook.jpa.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OutboxRepository extends JpaRepository<OutboxEvent,String> {}
package dev.handbook.jpa.repository;
import dev.handbook.jpa.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
public interface IdempotencyRepository extends JpaRepository<IdempotencyRecord,Long> {}
package dev.handbook.hld.persistence;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrderJpaRepository extends JpaRepository<OrderRow,String> {}
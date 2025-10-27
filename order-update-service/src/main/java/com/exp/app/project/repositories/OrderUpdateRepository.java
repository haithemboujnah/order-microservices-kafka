package com.exp.app.project.repositories;

import com.exp.app.project.entities.OrderUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OrderUpdateRepository extends JpaRepository<OrderUpdate, Long> {
    Optional<OrderUpdate> findByOrderNumber(String orderNumber);
}

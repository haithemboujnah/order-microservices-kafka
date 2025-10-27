package com.exp.app.project.repositories;

import com.exp.app.project.entities.OrderRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderReadRepository extends JpaRepository<OrderRead, Long> {
    List<OrderRead> findByCustomerName(String customerName);
    List<OrderRead> findByStatus(String status);
    OrderRead findByOrderNumber(String orderNumber);
}
package com.exp.app.project.repositories;

import com.exp.app.project.entities.OrderDelete;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderDeleteRepository extends JpaRepository<OrderDelete, Long> {
    List<OrderDelete> findByActiveTrue();
    Optional<OrderDelete> findByIdAndActiveTrue(Long id);
    Optional<OrderDelete> findByOrderNumberAndActiveTrue(String orderNumber);

    @Modifying
    @Transactional
    @Query("UPDATE OrderDelete o SET o.active = false, o.deletedAt = CURRENT_TIMESTAMP WHERE o.id = :id")
    void softDelete(@Param("id") Long id);

    @Transactional
    default void softDeleteOrder(Long orderId) {
        findById(orderId).ifPresent(order -> {
            order.setActive(false);
            order.setDeletedAt(java.time.LocalDateTime.now());
            save(order);
        });
    }
}
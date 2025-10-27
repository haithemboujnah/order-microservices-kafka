package com.exp.app.project.services;

import com.exp.app.project.entities.OrderUpdate;
import com.exp.app.project.entities.OrderUpdateEvent;
import com.exp.app.project.repositories.OrderUpdateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderUpdateService {

    @Autowired
    private OrderUpdateRepository orderUpdateRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "orders";

    public OrderUpdate updateOrderStatus(Long orderId, String status) {
        OrderUpdate order = orderUpdateRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String oldStatus = order.getStatus();
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());

        OrderUpdate updatedOrder = orderUpdateRepository.save(order);

        OrderUpdateEvent event = new OrderUpdateEvent("ORDER_UPDATED", updatedOrder, oldStatus);
        kafkaTemplate.send(TOPIC, event);

        System.out.println("✅ Status updated: " + orderId + " from " + oldStatus + " to " + status);
        return updatedOrder;
    }

    public OrderUpdate updateOrder(Long orderId, Map<String, Object> updates) {
        OrderUpdate order = orderUpdateRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        updates.forEach((key, value) -> {
            switch (key) {
                case "customerName" -> order.setCustomerName((String) value);
                case "product" -> order.setProduct((String) value);
                case "quantity" -> order.setQuantity((Integer) value);
                case "totalAmount" -> order.setTotalAmount((Double) value);
                case "status" -> order.setStatus((String) value);
            }
        });

        order.setUpdatedAt(LocalDateTime.now());
        OrderUpdate updatedOrder = orderUpdateRepository.save(order);

        OrderUpdateEvent event = new OrderUpdateEvent("ORDER_UPDATED", updatedOrder, "DETAILS_UPDATED");
        kafkaTemplate.send(TOPIC, event);

        System.out.println("✅ Order updated: " + orderId);
        return updatedOrder;
    }
}


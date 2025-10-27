package com.exp.app.project.services;

import com.exp.app.project.entities.OrderDelete;
import com.exp.app.project.entities.OrderDeleteEvent;
import com.exp.app.project.repositories.OrderDeleteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OrderDeleteService {

    @Autowired
    private OrderDeleteRepository orderDeleteRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "orders";

    public void deleteOrder(Long orderId) {
        OrderDelete order = orderDeleteRepository.findByIdAndActiveTrue(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found or already deleted"));

        // Utiliser la méthode alternative
        orderDeleteRepository.softDeleteOrder(orderId);

        // Send delete event to Kafka
        OrderDeleteEvent event = new OrderDeleteEvent("ORDER_DELETED", order);
        kafkaTemplate.send(TOPIC, event);

        System.out.println("✅ Order soft deleted: " + order.getOrderNumber());
    }

    public void hardDeleteOrder(Long orderId) {
        OrderDelete order = orderDeleteRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        orderDeleteRepository.deleteById(orderId);

        // Send delete event to Kafka
        OrderDeleteEvent event = new OrderDeleteEvent("ORDER_DELETED", order);
        kafkaTemplate.send(TOPIC, event);

        System.out.println("✅ Order hard deleted: " + order.getOrderNumber());
    }

    // Méthode alternative plus simple
    public void softDeleteOrderAlternative(Long orderId) {
        OrderDelete order = orderDeleteRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.isActive()) {
            order.setActive(false);
            order.setDeletedAt(java.time.LocalDateTime.now());
            orderDeleteRepository.save(order);

            OrderDeleteEvent event = new OrderDeleteEvent("ORDER_DELETED", order);
            kafkaTemplate.send(TOPIC, event);

            System.out.println("✅ Order soft deleted (alternative): " + order.getOrderNumber());
        } else {
            System.out.println("⚠️ Order already deleted: " + order.getOrderNumber());
        }
    }
}
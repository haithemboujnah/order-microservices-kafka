package com.exp.app.project.services;

import com.exp.app.project.entities.OrderDelete;
import com.exp.app.project.repositories.OrderDeleteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderDeleteConsumer {

    @Autowired
    private OrderDeleteRepository orderDeleteRepository;

    @KafkaListener(topics = "orders", groupId = "order-delete-group")
    @Transactional
    public void consumeOrderEvent(@Payload Map<String, Object> eventData) {
        try {
            String eventType = (String) eventData.get("eventType");

            if ("ORDER_CREATED".equals(eventType)) {
                processOrderCreated(eventData);
            } else if ("ORDER_DELETED".equals(eventType)) {
                processOrderDeleted(eventData);
            }
        } catch (Exception e) {
            System.err.println("❌ Error in delete consumer: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void processOrderCreated(Map<String, Object> eventData) {
        try {
            Long orderId = ((Number) eventData.get("orderId")).longValue();

            if (!orderDeleteRepository.existsById(orderId)) {
                OrderDelete order = new OrderDelete();
                order.setId(orderId);
                order.setOrderNumber((String) eventData.get("orderNumber"));
                order.setCustomerName((String) eventData.get("customerName"));
                order.setProduct((String) eventData.get("product"));
                order.setQuantity(((Number) eventData.get("quantity")).intValue());
                order.setTotalAmount(((Number) eventData.get("totalAmount")).doubleValue());
                order.setStatus((String) eventData.get("status"));
                order.setActive(true);
                order.setCreatedAt(extractDateTime(eventData.get("createdAt")));

                orderDeleteRepository.save(order);
                System.out.println("✅ Order created in delete DB: " + order.getOrderNumber());
            }
        } catch (Exception e) {
            System.err.println("❌ Error creating order in delete service: " + e.getMessage());
        }
    }

    private void processOrderDeleted(Map<String, Object> eventData) {
        try {
            Long orderId = ((Number) eventData.get("orderId")).longValue();
            orderDeleteRepository.softDelete(orderId);
            System.out.println("✅ Order soft deleted in delete service: " + orderId);
        } catch (Exception e) {
            System.err.println("❌ Error deleting order in delete service: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private LocalDateTime extractDateTime(Object value) {
        if (value instanceof Map) {
            Map<String, Object> dateMap = (Map<String, Object>) value;
            return LocalDateTime.of(
                    ((Number) dateMap.get("year")).intValue(),
                    ((Number) dateMap.get("monthValue")).intValue(),
                    ((Number) dateMap.get("dayOfMonth")).intValue(),
                    ((Number) dateMap.get("hour")).intValue(),
                    ((Number) dateMap.get("minute")).intValue(),
                    ((Number) dateMap.get("second")).intValue()
            );
        }
        return LocalDateTime.now();
    }
}
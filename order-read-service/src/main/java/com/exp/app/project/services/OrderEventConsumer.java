package com.exp.app.project.services;

import com.exp.app.project.entities.OrderRead;
import com.exp.app.project.repositories.OrderReadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderEventConsumer {

    @Autowired
    private OrderReadRepository orderReadRepository;

    @KafkaListener(topics = "orders", groupId = "order-read-group")
    @Transactional
    public void consumeOrderEvent(@Payload Map<String, Object> eventData) {
        try {
            String eventType = (String) eventData.get("eventType");
            System.out.println("📥 Received event: " + eventType);

            if ("ORDER_CREATED".equals(eventType)) {
                processOrderCreated(eventData);
            } else if ("ORDER_UPDATED".equals(eventType)) {
                processOrderUpdated(eventData);
            } else if ("ORDER_DELETED".equals(eventType)) {
                processOrderDeleted(eventData);
            }

        } catch (Exception e) {
            System.err.println("❌ Error processing event: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void processOrderCreated(Map<String, Object> eventData) {
        try {
            Long orderId = ((Number) eventData.get("orderId")).longValue();
            String orderNumber = (String) eventData.get("orderNumber");

            if (!orderReadRepository.existsById(orderId)) {
                OrderRead order = new OrderRead();
                order.setId(orderId);
                order.setOrderNumber(orderNumber);
                order.setCustomerName((String) eventData.get("customerName"));
                order.setProduct((String) eventData.get("product"));
                order.setQuantity(((Number) eventData.get("quantity")).intValue());
                order.setTotalAmount(((Number) eventData.get("totalAmount")).doubleValue());
                order.setStatus((String) eventData.get("status"));
                order.setCreatedAt(extractDateTime(eventData.get("createdAt")));
                order.setUpdatedAt(LocalDateTime.now());

                orderReadRepository.save(order);
                System.out.println("✅ Order saved to read DB: " + orderNumber);
            }
        } catch (Exception e) {
            System.err.println("❌ Error creating order: " + e.getMessage());
        }
    }

    private void processOrderUpdated(Map<String, Object> eventData) {
        try {
            Long orderId = ((Number) eventData.get("orderId")).longValue();
            orderReadRepository.findById(orderId).ifPresent(order -> {
                order.setStatus((String) eventData.get("status"));
                order.setCustomerName((String) eventData.get("customerName"));
                order.setProduct((String) eventData.get("product"));
                order.setQuantity(((Number) eventData.get("quantity")).intValue());
                order.setTotalAmount(((Number) eventData.get("totalAmount")).doubleValue());
                order.setUpdatedAt(LocalDateTime.now());

                orderReadRepository.save(order);
                System.out.println("✅ Order updated in read DB: " + order.getOrderNumber());
            });
        } catch (Exception e) {
            System.err.println("❌ Error updating order: " + e.getMessage());
        }
    }

    private void processOrderDeleted(Map<String, Object> eventData) {
        try {
            Long orderId = ((Number) eventData.get("orderId")).longValue();
            orderReadRepository.deleteById(orderId);
            System.out.println("✅ Order deleted from read DB: " + orderId);
        } catch (Exception e) {
            System.err.println("❌ Error deleting order: " + e.getMessage());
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
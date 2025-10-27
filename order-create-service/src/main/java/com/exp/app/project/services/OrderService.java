package com.exp.app.project.services;

import com.exp.app.project.entities.Order;
import com.exp.app.project.entities.OrderEvent;
import com.exp.app.project.repositories.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "orders";

    public Order createOrder(Order order) {
        Order savedOrder = orderRepository.save(order);

        OrderEvent event = new OrderEvent("ORDER_CREATED", savedOrder);
        kafkaTemplate.send(TOPIC, event);

        System.out.println("✅ Order created: " + savedOrder.getOrderNumber());
        return savedOrder;
    }
}


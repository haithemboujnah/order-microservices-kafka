package com.exp.app.project.services;

import com.exp.app.project.entities.OrderRead;
import com.exp.app.project.repositories.OrderReadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class OrderReadService {

    @Autowired
    private OrderReadRepository orderReadRepository;

    public List<OrderRead> getAllOrders() {
        return orderReadRepository.findAll();
    }

    public Optional<OrderRead> getOrderById(Long id) {
        return orderReadRepository.findById(id);
    }

    public OrderRead getOrderByOrderNumber(String orderNumber) {
        return orderReadRepository.findByOrderNumber(orderNumber);
    }

    public List<OrderRead> getOrdersByCustomer(String customerName) {
        return orderReadRepository.findByCustomerName(customerName);
    }

    public List<OrderRead> getOrdersByStatus(String status) {
        return orderReadRepository.findByStatus(status);
    }
}


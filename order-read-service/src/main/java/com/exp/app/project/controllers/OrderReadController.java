package com.exp.app.project.controllers;

import com.exp.app.project.entities.OrderRead;
import com.exp.app.project.services.OrderReadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
public class OrderReadController {

    @Autowired
    private OrderReadService orderReadService;

    @GetMapping
    public ResponseEntity<List<OrderRead>> getAllOrders() {
        return ResponseEntity.ok(orderReadService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRead> getOrderById(@PathVariable Long id) {
        Optional<OrderRead> order = orderReadService.getOrderById(id);
        return order.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderRead> getOrderByNumber(@PathVariable String orderNumber) {
        OrderRead order = orderReadService.getOrderByOrderNumber(orderNumber);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @GetMapping("/customer/{customerName}")
    public ResponseEntity<List<OrderRead>> getOrdersByCustomer(@PathVariable String customerName) {
        return ResponseEntity.ok(orderReadService.getOrdersByCustomer(customerName));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderRead>> getOrdersByStatus(@PathVariable String status) {
        return ResponseEntity.ok(orderReadService.getOrdersByStatus(status));
    }
}
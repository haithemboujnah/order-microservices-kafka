package com.exp.app.project.controllers;

import com.exp.app.project.entities.OrderUpdate;
import com.exp.app.project.services.OrderUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderUpdateController {

    @Autowired
    private OrderUpdateService orderUpdateService;

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderUpdate> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        OrderUpdate updatedOrder = orderUpdateService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(updatedOrder);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<OrderUpdate> updateOrder(
            @PathVariable Long orderId,
            @RequestBody Map<String, Object> updates) {
        OrderUpdate updatedOrder = orderUpdateService.updateOrder(orderId, updates);
        return ResponseEntity.ok(updatedOrder);
    }
}

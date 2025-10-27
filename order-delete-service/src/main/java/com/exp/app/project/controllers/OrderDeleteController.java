package com.exp.app.project.controllers;

import com.exp.app.project.repositories.OrderDeleteRepository;
import com.exp.app.project.services.OrderDeleteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderDeleteController {

    @Autowired
    private OrderDeleteService orderDeleteService;
    private OrderDeleteRepository orderDeleteRepository;

    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long orderId) {
        try {
            orderDeleteService.softDeleteOrderAlternative(orderId);
            return ResponseEntity.ok("Order soft deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error deleting order: " + e.getMessage());
        }
    }

    @DeleteMapping("/{orderId}/hard")
    public ResponseEntity<String> hardDeleteOrder(@PathVariable Long orderId) {
        try {
            orderDeleteService.hardDeleteOrder(orderId);
            return ResponseEntity.ok("Order hard deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error hard deleting order: " + e.getMessage());
        }
    }

    // Endpoint pour tester
    @GetMapping("/test/{orderId}")
    public ResponseEntity<String> testOrder(@PathVariable Long orderId) {
        try {
            boolean exists = orderDeleteRepository.existsById(orderId);
            return ResponseEntity.ok("Order exists: " + exists);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }
}

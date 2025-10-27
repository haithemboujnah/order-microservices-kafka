package com.exp.app.project.entities;

import java.time.LocalDateTime;

public class OrderDeleteEvent {
    private String eventType;
    private Long orderId;
    private String orderNumber;
    private String customerName;
    private String product;
    private LocalDateTime deletedAt;

    public OrderDeleteEvent() {}

    public OrderDeleteEvent(String eventType, OrderDelete order) {
        this.eventType = eventType;
        this.orderId = order.getId();
        this.orderNumber = order.getOrderNumber();
        this.customerName = order.getCustomerName();
        this.product = order.getProduct();
        this.deletedAt = LocalDateTime.now();
    }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getProduct() { return product; }
    public void setProduct(String product) { this.product = product; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
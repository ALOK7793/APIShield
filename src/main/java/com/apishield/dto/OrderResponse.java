package com.apishield.dto;

public class OrderResponse {

    private Long id;
    private String productName;
    private Long ownerId;

    public OrderResponse(Long id, String productName, Long ownerId) {
        this.id = id;
        this.productName = productName;
        this.ownerId = ownerId;
    }

    public Long getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public Long getOwnerId() {
        return ownerId;
    }
}
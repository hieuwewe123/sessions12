package com.example.orderservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShippingStatusEvent {

    private Long orderId;
    private Long shippingId;
    private String status;           // PENDING, SHIPPING, DELIVERED, FAILED, RETURNED
    private String shipperName;
    private String note;
    private LocalDateTime updatedAt;

    // Helper method
    public boolean isDelivered() {
        return "DELIVERED".equalsIgnoreCase(status);
    }
}
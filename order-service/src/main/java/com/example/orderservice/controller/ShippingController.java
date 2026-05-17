package com.example.orderservice.controller;

import com.example.demos.event.ShippingStatusEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    private final KafkaTemplate<String, ShippingStatusEvent> kafkaTemplate;

    public ShippingController(KafkaTemplate<String, ShippingStatusEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Shipper cập nhật trạng thái giao hàng
     */
    @PostMapping("/update")
    public ResponseEntity<String> updateShippingStatus(@RequestBody ShippingStatusEvent event) {

        event.setUpdatedAt(LocalDateTime.now());

        // Gửi event vào Kafka
        kafkaTemplate.send("shipping-events", event.getOrderId().toString(), event);

        System.out.println("🚚 Đã gửi ShippingStatusEvent: Order " + event.getOrderId()
                + " -> " + event.getStatus());

        return ResponseEntity.ok("Cập nhật trạng thái giao hàng thành công cho order: " + event.getOrderId());
    }
}
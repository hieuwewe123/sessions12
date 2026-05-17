package com.example.orderservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long customerId;

    @ElementCollection
    private List<OrderItem> items = new ArrayList<>();

    private BigDecimal totalAmount;
    private String status = "PENDING";

    private LocalDateTime createdAt = LocalDateTime.now();
}

@Embeddable
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
class OrderItem {
    private Long productId;
    private Integer quantity;
    private BigDecimal price;
}
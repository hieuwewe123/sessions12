package com.example.demos.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlashSaleOrderEvent {

    private Long orderId;           // Tạm thời null, sẽ generate sau
    private Long userId;
    private Long productId;
    private Integer quantity;
    private BigDecimal price;       // Giá flash sale
    private BigDecimal totalAmount;
    private LocalDateTime orderTime;
    private String transactionId;
}
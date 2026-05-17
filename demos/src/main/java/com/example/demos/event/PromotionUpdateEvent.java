package com.example.demos.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PromotionUpdateEvent {

    private Long productId;
    private String promotionType;     // FLASH_SALE, DISCOUNT, etc.
    private Double discountPercent;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public String toJson() {
        // Có thể dùng ObjectMapper sau này
        return String.format("{\"productId\":%d,\"promotionType\":\"%s\"}", productId, promotionType);
    }
}
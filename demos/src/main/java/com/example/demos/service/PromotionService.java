package com.example.demos.service;

import com.example.demos.event.PromotionUpdateEvent;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PromotionService {

    private final RedisTemplate<String, Object> redisTemplate;

    public PromotionService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Admin cập nhật khuyến mãi → Publish thông báo
     */
    public void publishPromotionUpdate(PromotionUpdateEvent event) {
        redisTemplate.convertAndSend("promotion-updates", event);

        System.out.println("🚀 Đã publish promotion update cho productId = " + event.getProductId());
    }
}
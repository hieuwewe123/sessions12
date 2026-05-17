package com.example.demos.listener;

import com.example.demos.event.PromotionUpdateEvent;
import com.example.demos.service.ProductService;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class PromotionSubscriber implements MessageListener {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductService productService;

    public PromotionSubscriber(RedisTemplate<String, Object> redisTemplate, ProductService productService) {
        this.redisTemplate = redisTemplate;
        this.productService = productService;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String channel = new String(message.getChannel());
            String body = new String(message.getBody());

            System.out.println("📥 Nhận được promotion update từ channel: " + channel);

            // Parse event (cách đơn giản)
            // Trong thực tế nên dùng ObjectMapper
            Long productId = extractProductId(body);

            if (productId != null) {
                // Xóa cache để lần sau lấy dữ liệu mới từ DB
                productService.evictProductCache(productId);
                System.out.println("✅ Đã xóa cache sản phẩm " + productId + " → Giá mới sẽ được load");
            }

        } catch (Exception e) {
            System.err.println("Lỗi xử lý promotion message: " + e.getMessage());
        }
    }

    private Long extractProductId(String body) {
        // Cách parse đơn giản (demo). Nên cải tiến bằng Jackson
        try {
            if (body.contains("productId")) {
                String idStr = body.substring(body.indexOf(":") + 1, body.indexOf(","));
                return Long.parseLong(idStr.trim());
            }
        } catch (Exception ignored) {}
        return null;
    }
}
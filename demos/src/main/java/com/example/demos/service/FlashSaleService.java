package com.example.demos.service;

import com.example.demos.event.FlashSaleOrderEvent;
import com.example.demos.repository.ProductRepository;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class FlashSaleService {

    private final RedissonClient redissonClient;
    private final KafkaTemplate<String, FlashSaleOrderEvent> kafkaTemplate;
    private final ProductRepository productRepository; // Để lấy thông tin sản phẩm

    public FlashSaleService(RedissonClient redissonClient,
                            KafkaTemplate<String, FlashSaleOrderEvent> kafkaTemplate,
                            ProductRepository productRepository) {
        this.redissonClient = redissonClient;
        this.kafkaTemplate = kafkaTemplate;
        this.productRepository = productRepository;
    }

    /**
     * API MUA FLASH SALE - BẤT TỬ
     */
    public String buyFlashSale(Long productId, Long userId, Integer quantity) {
        String lockKey = "flashsale:lock:product:" + productId;
        String stockKey = "flashsale:stock:" + productId;

        RLock lock = redissonClient.getLock(lockKey);

        try {
            // Thử lock tối đa 5 giây, lock giữ tối đa 10 giây
            boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);

            if (!isLocked) {
                return "Hệ thống đang xử lý cao, vui lòng thử lại sau!";
            }

            // Kiểm tra và trừ tồn kho trên Redis
            Integer currentStock = (Integer) redissonClient.getBucket(stockKey).get();

            if (currentStock == null || currentStock < quantity) {
                return "Sản phẩm đã hết hàng hoặc không đủ số lượng!";
            }

            // Trừ tồn kho nguyên tử
            redissonClient.getBucket(stockKey).set(currentStock - quantity);

            // Tạo event
            FlashSaleOrderEvent event = new FlashSaleOrderEvent(
                    null,
                    userId,
                    productId,
                    quantity,
                    BigDecimal.valueOf(299000), // Giá flash sale (có thể lấy từ cache)
                    BigDecimal.valueOf(299000).multiply(BigDecimal.valueOf(quantity)),
                    LocalDateTime.now(),
                    UUID.randomUUID().toString()
            );

            // Gửi event vào Kafka để xử lý bất đồng bộ
            kafkaTemplate.send("flashsale-orders", productId.toString(), event);

            System.out.println("✅ FLASH SALE THÀNH CÔNG | User: " + userId
                    + " | Product: " + productId + " | Còn: " + (currentStock - quantity));

            return "Đặt hàng Flash Sale thành công! Còn lại: " + (currentStock - quantity) + " sản phẩm.";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Lỗi hệ thống!";
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * Khởi tạo Flash Sale (Admin gọi khi bắt đầu sự kiện)
     */
    public void initFlashSale(Long productId, Integer stock) {
        String stockKey = "flashsale:stock:" + productId;
        redissonClient.getBucket(stockKey).set(stock);
        System.out.println("🚀 Khởi tạo Flash Sale cho product " + productId + " với số lượng: " + stock);
    }
}
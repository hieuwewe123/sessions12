package com.example.demos.service;

import com.example.demos.entity.Order;
import com.example.demos.entity.Product;
import com.example.demos.event.OrderCreatedEvent;
import com.example.demos.repository.OrderRepository;
import com.example.demos.repository.ProductRepository;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final RedissonClient redissonClient;
    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        RedissonClient redissonClient,
                        KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.redissonClient = redissonClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    @CacheEvict(value = "products", key = "#productId")   // Xóa cache sản phẩm sau khi mua
    public String createOrder(Long productId, Long userId, Integer quantity) {
        String lockKey = "lock:product:" + productId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean locked = lock.tryLock(8, 20, TimeUnit.SECONDS);  // Chờ tối đa 8s

            if (!locked) {
                return "Hệ thống đang bận, vui lòng thử lại sau!";
            }

            // Kiểm tra và trừ tồn kho an toàn
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));

            if (product.getStock() < quantity) {
                return "Sản phẩm chỉ còn " + product.getStock() + " cái!";
            }

            // Trừ tồn kho
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);

            // Tạo đơn hàng
            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
            order.setStatus("PENDING");

            Order savedOrder = orderRepository.save(order);

            // Gửi event Kafka
            OrderCreatedEvent event = new OrderCreatedEvent(
                    savedOrder.getId(), userId, productId, quantity, savedOrder.getTotalAmount()
            );
            kafkaTemplate.send("order-events", savedOrder.getId().toString(), event);

            return "Đặt hàng thành công! Còn lại: " + product.getStock() + " cái.";

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Lỗi hệ thống!";
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
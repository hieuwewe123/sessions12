package com.example.demos.listener;

import com.example.demos.event.FlashSaleOrderEvent;
import com.example.demos.entity.Order;
import com.example.demos.repository.OrderRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FlashSaleOrderConsumer {

    private final OrderRepository orderRepository;

    public FlashSaleOrderConsumer(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(topics = "flashsale-orders", groupId = "order-processing-group")
    @Transactional
    public void handleFlashSaleOrder(FlashSaleOrderEvent event) {
        try {
            Order order = new Order();
            order.setUserId(event.getUserId());
            order.setProductId(event.getProductId());
            order.setQuantity(event.getQuantity());
            order.setTotalAmount(event.getTotalAmount());
            order.setStatus("COMPLETED");           // Flash sale thường auto confirm
            order.setOrderType("FLASH_SALE");

            orderRepository.save(order);

            System.out.println("💾 Đã lưu đơn hàng Flash Sale vào DB | OrderId: " + order.getId());
        } catch (Exception e) {
            System.err.println("Lỗi lưu đơn hàng Flash Sale: " + e.getMessage());
            // TODO: Có thể gửi vào DLQ
        }
    }
}
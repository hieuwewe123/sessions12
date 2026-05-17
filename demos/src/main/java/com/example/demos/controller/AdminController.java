package com.example.demos.controller;

import com.example.demos.entity.Product;
import com.example.demos.event.PromotionUpdateEvent;
import com.example.demos.service.OrderService;
import com.example.demos.service.ProductService;
import com.example.demos.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ProductService productService;
    private final PromotionService promotionService;
    private final OrderService orderService;

    public AdminController(ProductService productService,
                           PromotionService promotionService,
                           OrderService orderService) {
        this.productService = productService;
        this.promotionService = promotionService;
        this.orderService = orderService;
    }

    // ========================= PRODUCT MANAGEMENT =========================

    @PostMapping("/products")
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        Product saved = productService.createProduct(product);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Đã xóa sản phẩm id: " + id);
    }

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // ========================= PROMOTION & PUB/SUB =========================

    /**
     * Cập nhật khuyến mãi thời gian thực → Publish qua Redis Pub/Sub
     */
    @PostMapping("/promotions")
    public ResponseEntity<String> updatePromotion(@RequestBody PromotionUpdateEvent event) {
        promotionService.publishPromotionUpdate(event);
        return ResponseEntity.ok("✅ Đã broadcast khuyến mãi mới cho productId: "
                + event.getProductId() + " đến tất cả services");
    }

    // ========================= FLASH SALE & OVERSSELLING =========================

    @PostMapping("/flashsale/stock")
    public ResponseEntity<String> updateStock(@RequestParam Long productId,
                                              @RequestParam Integer newStock) {
        String result = productService.updateStock(productId, newStock);
        return ResponseEntity.ok(result);
    }

    // ========================= STATISTICS =========================

    @GetMapping("/orders/today")
    public ResponseEntity<String> getTodayOrders() {
        // Có thể mở rộng sau
        return ResponseEntity.ok("Tổng đơn hàng hôm nay: ...");
    }

    @GetMapping("/cache/clear")
    public ResponseEntity<String> clearAllCache() {
        productService.clearAllCache();
        return ResponseEntity.ok("Đã xóa toàn bộ cache Redis");
    }
}
package com.example.demos.controller;

import com.example.demos.service.FlashSaleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/flashsale")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    public FlashSaleController(FlashSaleService flashSaleService) {
        this.flashSaleService = flashSaleService;
    }

    @PostMapping("/buy")
    public ResponseEntity<String> buy(@RequestParam Long productId,
                                      @RequestParam Long userId,
                                      @RequestParam(defaultValue = "1") Integer quantity) {
        String result = flashSaleService.buyFlashSale(productId, userId, quantity);
        return ResponseEntity.ok(result);
    }

    // Admin khởi tạo flash sale
    @PostMapping("/init")
    public ResponseEntity<String> init(@RequestParam Long productId, @RequestParam Integer stock) {
        flashSaleService.initFlashSale(productId, stock);
        return ResponseEntity.ok("Khởi tạo Flash Sale thành công!");
    }
}
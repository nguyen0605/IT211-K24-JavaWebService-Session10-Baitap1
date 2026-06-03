package com.example.bt1.controller;

import com.example.bt1.dto.CartItemRequest;
import com.example.bt1.entity.CartItem;
import com.example.bt1.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@Slf4j
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * POST /api/cart/add - Thêm sản phẩm vào giỏ hàng
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@Valid @RequestBody CartItemRequest request, BindingResult bindingResult) {
        log.info("Request POST /api/cart/add: userId={}, productId={}, quantity={}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> {
                errors.put(error.getField(), error.getDefaultMessage());
                log.warn("Validation lỗi - field={}, message={}", error.getField(), error.getDefaultMessage());
            });
            return ResponseEntity.badRequest().body(errors);
        }

        CartItem item = cartService.addToCart(request);
        log.info("Thêm giỏ hàng thành công: id={}", item.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }

    /**
     * GET /api/cart/{userId} - Lấy danh sách sản phẩm trong giỏ
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<CartItem>> getCart(@PathVariable String userId) {
        log.info("Request GET /api/cart/{}", userId);
        List<CartItem> items = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(items);
    }

    /**
     * GET /api/cart - Lấy tất cả CartItem
     */
    @GetMapping
    public ResponseEntity<List<CartItem>> getAllCartItems() {
        log.info("Request GET /api/cart");
        return ResponseEntity.ok(cartService.getAllCartItems());
    }

    /**
     * GET /api/cart/item/{id} - Lấy CartItem theo ID
     */
    @GetMapping("/item/{id}")
    public ResponseEntity<CartItem> getCartItemById(@PathVariable Long id) {
        log.info("Request GET /api/cart/item/{}", id);
        return ResponseEntity.ok(cartService.getCartItemById(id));
    }

    /**
     * PUT /api/cart/item/{id} - Cập nhật CartItem
     */
    @PutMapping("/item/{id}")
    public ResponseEntity<?> updateCartItem(@PathVariable Long id,
                                            @Valid @RequestBody CartItemRequest request,
                                            BindingResult bindingResult) {
        log.info("Request PUT /api/cart/item/{}", id);

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            bindingResult.getFieldErrors().forEach(error -> {
                errors.put(error.getField(), error.getDefaultMessage());
                log.warn("Validation lỗi - field={}, message={}", error.getField(), error.getDefaultMessage());
            });
            return ResponseEntity.badRequest().body(errors);
        }

        return ResponseEntity.ok(cartService.updateCartItem(id, request));
    }

    /**
     * DELETE /api/cart/item/{id} - Xóa CartItem
     */
    @DeleteMapping("/item/{id}")
    public ResponseEntity<Void> deleteCartItem(@PathVariable Long id) {
        log.info("Request DELETE /api/cart/item/{}", id);
        cartService.deleteCartItem(id);
        return ResponseEntity.noContent().build();
    }
}

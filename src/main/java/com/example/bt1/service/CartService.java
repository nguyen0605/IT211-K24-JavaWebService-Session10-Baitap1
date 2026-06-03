package com.example.bt1.service;

import com.example.bt1.dto.CartItemRequest;
import com.example.bt1.entity.CartItem;
import com.example.bt1.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;

    /**
     * Thêm sản phẩm vào giỏ hàng.
     * Nếu sản phẩm đã tồn tại trong giỏ của user, cộng dồn số lượng.
     * Nếu chưa có, tạo mới.
     */
    public CartItem addToCart(CartItemRequest request) {
        log.info("Nhận yêu cầu thêm giỏ hàng: userId={}, productId={}, quantity={}",
                request.getUserId(), request.getProductId(), request.getQuantity());

        Optional<CartItem> existingItem = cartItemRepository.findByUserIdAndProductId(
                request.getUserId(), request.getProductId());

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int oldQuantity = item.getQuantity();
            item.setQuantity(oldQuantity + request.getQuantity());
            CartItem saved = cartItemRepository.save(item);
            log.info("Cộng dồn số lượng: productId={}, số lượng cũ={}, số lượng mới={}",
                    request.getProductId(), oldQuantity, saved.getQuantity());
            return saved;
        } else {
            CartItem newItem = CartItem.builder()
                    .userId(request.getUserId())
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .build();
            CartItem saved = cartItemRepository.save(newItem);
            log.info("Tạo mới CartItem: id={}, userId={}, productId={}, quantity={}",
                    saved.getId(), saved.getUserId(), saved.getProductId(), saved.getQuantity());
            return saved;
        }
    }

    /**
     * Lấy danh sách giỏ hàng theo userId
     */
    public List<CartItem> getCartByUserId(String userId) {
        log.info("Lấy giỏ hàng cho userId={}", userId);
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        log.info("Tìm thấy {} sản phẩm trong giỏ hàng của userId={}", items.size(), userId);
        return items;
    }

    /**
     * Lấy tất cả CartItem
     */
    public List<CartItem> getAllCartItems() {
        log.info("Lấy tất cả CartItem");
        return cartItemRepository.findAll();
    }

    /**
     * Lấy CartItem theo ID
     */
    public CartItem getCartItemById(Long id) {
        log.info("Lấy CartItem theo id={}", id);
        return cartItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy CartItem với id={}", id);
                    return new RuntimeException("Không tìm thấy CartItem với id=" + id);
                });
    }

    /**
     * Cập nhật CartItem
     */
    public CartItem updateCartItem(Long id, CartItemRequest request) {
        log.info("Cập nhật CartItem id={}, dữ liệu mới: userId={}, productId={}, quantity={}",
                id, request.getUserId(), request.getProductId(), request.getQuantity());
        CartItem item = getCartItemById(id);
        item.setUserId(request.getUserId());
        item.setProductId(request.getProductId());
        item.setQuantity(request.getQuantity());
        CartItem saved = cartItemRepository.save(item);
        log.info("Đã cập nhật CartItem id={} thành công", id);
        return saved;
    }

    /**
     * Xóa CartItem theo ID
     */
    public void deleteCartItem(Long id) {
        log.info("Xóa CartItem id={}", id);
        CartItem item = getCartItemById(id);
        cartItemRepository.delete(item);
        log.info("Đã xóa CartItem id={} thành công", id);
    }
}

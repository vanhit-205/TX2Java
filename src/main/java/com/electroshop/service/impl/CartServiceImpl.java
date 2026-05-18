package com.electroshop.service.impl;

import com.electroshop.dto.request.CartItemRequest;
import com.electroshop.dto.request.UpdateCartItemRequest;
import com.electroshop.dto.response.CartResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.CartItem;
import com.electroshop.entity.Product;
import com.electroshop.entity.User;
import com.electroshop.exception.BadRequestException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.mapper.CartMapper;
import com.electroshop.repository.CartItemRepository;
import com.electroshop.repository.CartRepository;
import com.electroshop.repository.ProductRepository;
import com.electroshop.repository.UserRepository;
import com.electroshop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        Cart cart = getOrCreateCart();
        Product product = productRepository.findByIdAndActiveTrue(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    cart.getItems().add(newItem);
                    return newItem;
                });
        int newQuantity = item.getQuantity() + request.getQuantity();
        validateStock(product, newQuantity);
        item.setQuantity(newQuantity);
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponse getCurrentCart() {
        return cartMapper.toResponse(getOrCreateCart());
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long cartItemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findByIdAndCartUserEmail(cartItemId, currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        validateStock(item.getProduct(), request.getQuantity());
        item.setQuantity(request.getQuantity());
        return cartMapper.toResponse(item.getCart());
    }

    @Override
    @Transactional
    public void removeItem(Long cartItemId) {
        Cart cart = getOrCreateCart();
        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        cart.getItems().remove(item);
    }

    private Cart getOrCreateCart() {
        String email = currentEmail();
        return cartRepository.findByUserEmail(email).orElseGet(() -> {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    private void validateStock(Product product, int quantity) {
        if (!product.isActive()) {
            throw new BadRequestException("Product is inactive");
        }
        if (quantity > product.getStockQuantity()) {
            throw new BadRequestException("Quantity exceeds product stock");
        }
    }

    private String currentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}

package com.electroshop.service;

import com.electroshop.dto.request.CartItemRequest;
import com.electroshop.dto.request.UpdateCartItemRequest;
import com.electroshop.dto.response.CartResponse;

public interface CartService {
    CartResponse addItem(CartItemRequest request);

    CartResponse getCurrentCart();

    CartResponse updateItem(Long cartItemId, UpdateCartItemRequest request);

    void removeItem(Long cartItemId);
}

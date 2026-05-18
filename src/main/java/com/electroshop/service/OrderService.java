package com.electroshop.service;

import com.electroshop.dto.request.CreateOrderRequest;
import com.electroshop.dto.request.OrderStatusUpdateRequest;
import com.electroshop.dto.response.OrderResponse;
import com.electroshop.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);

    PageResponse<OrderResponse> getMyOrders(Pageable pageable);

    PageResponse<OrderResponse> getAllOrders(Pageable pageable);

    OrderResponse updateStatus(Long orderId, OrderStatusUpdateRequest request);
}

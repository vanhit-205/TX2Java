package com.electroshop.service.impl;

import com.electroshop.dto.request.CreateOrderRequest;
import com.electroshop.dto.request.OrderStatusUpdateRequest;
import com.electroshop.dto.response.OrderResponse;
import com.electroshop.dto.response.PageResponse;
import com.electroshop.entity.Cart;
import com.electroshop.entity.CartItem;
import com.electroshop.entity.Order;
import com.electroshop.entity.OrderItem;
import com.electroshop.entity.OrderStatus;
import com.electroshop.entity.Product;
import com.electroshop.exception.BadRequestException;
import com.electroshop.exception.ResourceNotFoundException;
import com.electroshop.mapper.OrderMapper;
import com.electroshop.repository.CartRepository;
import com.electroshop.repository.OrderRepository;
import com.electroshop.repository.UserRepository;
import com.electroshop.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        Cart cart = cartRepository.findByUserEmail(currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(userRepository.findByEmail(currentEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found")));
        order.setShippingAddress(request.getShippingAddress());
        order.setPhoneNumber(request.getPhoneNumber());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            if (!product.isActive()) {
                throw new BadRequestException("Product is inactive: " + product.getName());
            }
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw new BadRequestException("Not enough stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSubtotal(subtotal);
            order.getItems().add(orderItem);
            total = total.add(subtotal);
        }
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);
        cart.getItems().clear();
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getMyOrders(Pageable pageable) {
        return PageResponse.from(orderRepository.findByUserEmail(currentEmail(), pageable).map(orderMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(Pageable pageable) {
        return PageResponse.from(orderRepository.findAll(pageable).map(orderMapper::toResponse));
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        OrderStatus current = order.getStatus();
        OrderStatus next = request.getStatus();
        if (current == next) {
            return orderMapper.toResponse(order);
        }
        if (!allowedNextStatuses(current).contains(next)) {
            throw new BadRequestException("Invalid status transition from " + current + " to " + next);
        }
        if (next == OrderStatus.CANCELLED && current != OrderStatus.DELIVERED) {
            restoreStock(order);
        }
        order.setStatus(next);
        return orderMapper.toResponse(order);
    }

    private Set<OrderStatus> allowedNextStatuses(OrderStatus status) {
        return switch (status) {
            case PENDING -> EnumSet.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED);
            case CONFIRMED -> EnumSet.of(OrderStatus.SHIPPING, OrderStatus.CANCELLED);
            case SHIPPING -> EnumSet.of(OrderStatus.DELIVERED, OrderStatus.CANCELLED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    private void restoreStock(Order order) {
        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        });
    }

    private String currentEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}

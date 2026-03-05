package com.shopease.service.impl;

import com.shopease.dto.response.*;
import com.shopease.exception.BadRequestException;
import com.shopease.exception.ResourceNotFoundException;
import com.shopease.model.*;
import com.shopease.repository.*;
import com.shopease.service.interfaces.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    // 🔹 get logged user
    private User getLoggedUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    // ===============================
    // PLACE ORDER (CHECKOUT)
    // ===============================
    @Transactional
    @Override
    public OrderResponse placeOrder() {

        User user = getLoggedUser();

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Cart is empty"));

        if (cart.getItems().isEmpty())
            throw new BadRequestException("Cart has no items");

        // 🔹 Create order
        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PLACED)
                .createdAt(LocalDateTime.now())
                .build();
        order.setPaymentStatus(PaymentStatus.PENDING);
     // 🔥 STOCK VALIDATION + REDUCTION
        for (CartItem ci : cart.getItems()) {

            Product product = ci.getProduct();

            if (product.getStock() < ci.getQuantity()) {
                throw new RuntimeException(
                        product.getName() + " is out of stock");
            }

            // reduce stock
            product.setStock(product.getStock() - ci.getQuantity());
            productRepository.save(product);
        }

        // 🔹 Convert CartItems → OrderItems
        List<OrderItem> orderItems = cart.getItems()
                .stream()
                .map(ci -> OrderItem.builder()
                        .order(order)
                        .product(ci.getProduct())
                        .quantity(ci.getQuantity())
                        .price(ci.getProduct().getPrice())
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);

        // 🔹 calculate total
        double total = orderItems.stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        order.setTotalAmount(total);

        orderRepository.save(order);

        // 🔥 CLEAR CART AFTER ORDER
        cartItemRepository.deleteAll(cart.getItems());

        return mapToResponse(order);
    }
    
    
    @Transactional
    @Override
    public OrderResponse cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new RuntimeException("Order cannot be cancelled");
        }

        // 🔥 restore stock
        for (OrderItem item : order.getItems()) {

            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        return mapToResponse(order);
    }

    // ===============================
    // GET MY ORDERS
    // ===============================
    @Override
    public List<OrderResponse> getMyOrders() {

        User user = getLoggedUser();

        return orderRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    @Transactional
    @Override
    public OrderResponse makePayment(Long orderId) {

        User user = getLoggedUser();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUser().getId().equals(user.getId()))
            throw new RuntimeException("Unauthorized order access");

        // simulate payment success
        order.setPaymentStatus(PaymentStatus.SUCCESS);
        order.setStatus(OrderStatus.CONFIRMED);

        return mapToResponse(orderRepository.save(order));
    }
    
    @Transactional
    @Override
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        order.setStatus(status);

        orderRepository.save(order);

        return mapToResponse(order);
    }

    // ===============================
    // MAPPER
    // ===============================
    private OrderResponse mapToResponse(Order order) {

        return OrderResponse.builder()
                .orderId(order.getId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(order.getItems().stream()
                        .map(i -> OrderItemResponse.builder()
                                .productName(i.getProduct().getName())
                                .quantity(i.getQuantity())
                                .price(i.getPrice())
                                .subtotal(i.getPrice() * i.getQuantity())
                                .build())
                        .toList())
                .build();
    }
}
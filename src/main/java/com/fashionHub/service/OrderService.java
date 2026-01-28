package com.fashionHub.service;

import com.fashionHub.dto.OrderDTO;
import com.fashionHub.dto.OrderItemDTO;
import com.fashionHub.dto.ProductDTO;
import com.fashionHub.entity.*;
import com.fashionHub.exception.ResourceNotFoundException;
import com.fashionHub.repository.CartRepository;
import com.fashionHub.repository.OrderRepository;
import com.fashionHub.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    public Order createOrderFromCart(String userId, String razorpayOrderId, String customerName, 
                                     String customerEmail, String customerPhone, String shippingAddress) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        if (cart.getItems().isEmpty()) {
            throw new ResourceNotFoundException("Cart is empty");
        }
        
        Order order = Order.builder()
            .userId(userId)
            .razorpayOrderId(razorpayOrderId)
            .totalAmount(cart.getTotalPrice())
            .status(Order.OrderStatus.PENDING)
            .customerName(customerName)
            .customerEmail(customerEmail)
            .customerPhone(customerPhone)
            .shippingAddress(shippingAddress)
            .build();
        
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                .product(cartItem.getProduct())
                .quantity(cartItem.getQuantity())
                .priceAtPurchase(cartItem.getProduct().getPrice())
                .build();
            order.getItems().add(orderItem);
        }
        
        return orderRepository.save(order);
    }
    
    public OrderDTO getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return convertToDTO(order);
    }
    
    public OrderDTO getOrderByRazorpayId(String razorpayOrderId) {
        Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with razorpay id: " + razorpayOrderId));
        return convertToDTO(order);
    }
    
    public List<OrderDTO> getUserOrders(String userId) {
        return orderRepository.findByUserId(userId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public void updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        order.setStatus(status);
        orderRepository.save(order);
    }
    
    public void updateOrderStatusByRazorpayId(String razorpayOrderId, Order.OrderStatus status) {
        Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with razorpay id: " + razorpayOrderId));
        order.setStatus(status);
        orderRepository.save(order);
    }
    
    private OrderDTO convertToDTO(Order order) {
        return OrderDTO.builder()
            .id(order.getId())
            .userId(order.getUserId())
            .razorpayOrderId(order.getRazorpayOrderId())
            .totalAmount(order.getTotalAmount())
            .status(order.getStatus().toString())
            .items(order.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList()))
            .customerName(order.getCustomerName())
            .customerEmail(order.getCustomerEmail())
            .customerPhone(order.getCustomerPhone())
            .shippingAddress(order.getShippingAddress())
            .build();
    }
    
    private OrderItemDTO convertItemToDTO(OrderItem item) {
        return OrderItemDTO.builder()
            .id(item.getId())
            .product(ProductDTO.builder()
                .id(item.getProduct().getId())
                .name(item.getProduct().getName())
                .price(item.getProduct().getPrice())
                .imageUrl(item.getProduct().getImageUrl())
                .build())
            .quantity(item.getQuantity())
            .priceAtPurchase(item.getPriceAtPurchase())
            .subtotal(item.getSubtotal())
            .build();
    }
}

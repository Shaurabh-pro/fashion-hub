package com.fashionHub.service;

import com.fashionHub.dto.PaymentRequest;
import com.fashionHub.dto.PaymentResponse;
import com.fashionHub.entity.Order;
import com.fashionHub.entity.Payment;
import com.fashionHub.exception.PaymentVerificationException;
import com.fashionHub.exception.ResourceNotFoundException;
import com.fashionHub.repository.OrderRepository;
import com.fashionHub.repository.PaymentRepository;
import com.fashionHub.util.PaymentUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Value("${razorpay.key.secret:your-razorpay-secret-key}")
    private String razorpaySecret;
    
    public PaymentResponse createPaymentOrder(PaymentRequest paymentRequest) {
        try {
            Order order = orderRepository.findById(paymentRequest.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + paymentRequest.getOrderId()));
            
            // Generate Razorpay Order ID (in real scenario, you'd call Razorpay API)
            String razorpayOrderId = "order_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
            
            // Save payment record with pending status
            Payment payment = Payment.builder()
                    .razorpayOrderId(razorpayOrderId)
                    .order(order)
                    .amount(paymentRequest.getAmount())
                    .status(Payment.PaymentStatus.PENDING)
                    .build();
            
            Payment savedPayment = paymentRepository.save(payment);
            
            return PaymentResponse.builder()
                    .paymentId(savedPayment.getId())
                    .razorpayOrderId(razorpayOrderId)
                    .amount(paymentRequest.getAmount())
                    .status(Payment.PaymentStatus.PENDING.toString())
                    .orderId(order.getId())
                    .message("Payment order created successfully")
                    .build();
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to create payment order: " + e.getMessage());
        }
    }
    
    public Payment verifyPayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            // Verify Razorpay signature
            String calculatedSignature = PaymentUtil.verifySignature(razorpayOrderId, razorpayPaymentId, razorpaySignature, razorpaySecret);
            
            if (!calculatedSignature.equals(razorpaySignature)) {
                throw new PaymentVerificationException("Invalid payment signature");
            }
            
            // Get payment record
            Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + razorpayOrderId));
            
            // Update payment with success status
            payment.setRazorpayPaymentId(razorpayPaymentId);
            payment.setRazorpaySignature(razorpaySignature);
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            
            Payment savedPayment = paymentRepository.save(payment);
            
            // Update order status
            Order order = payment.getOrder();
            order.setStatus(Order.OrderStatus.PAID);
            orderRepository.save(order);
            
            return savedPayment;
            
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new PaymentVerificationException("Payment verification failed", e);
        }
    }
    
    public Payment getPaymentByOrderId(String razorpayOrderId) {
        return paymentRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + razorpayOrderId));
    }
    
    public Payment getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
    }
    
    public void handlePaymentFailure(String razorpayOrderId, String failureReason) {
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
            .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + razorpayOrderId));
        
        payment.setStatus(Payment.PaymentStatus.FAILED);
        payment.setFailureReason(failureReason);
        paymentRepository.save(payment);
        
        // Update order status
        Order order = payment.getOrder();
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
    }
}

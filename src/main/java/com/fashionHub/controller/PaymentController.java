package com.fashionHub.controller;

import com.fashionHub.dto.PaymentRequest;
import com.fashionHub.dto.PaymentResponse;
import com.fashionHub.dto.PaymentVerificationRequest;
import com.fashionHub.entity.Payment;
import com.fashionHub.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @PostMapping("/create")
    public ResponseEntity<PaymentResponse> createPaymentOrder(@RequestBody PaymentRequest paymentRequest) {
        try {
            PaymentResponse response = paymentService.createPaymentOrder(paymentRequest);
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create payment order: " + e.getMessage());
        }
    }
    
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestBody PaymentVerificationRequest request) {
        Payment payment = paymentService.verifyPayment(
            request.getRazorpayOrderId(),
            request.getRazorpayPaymentId(),
            request.getRazorpaySignature()
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("paymentId", payment.getId());
        response.put("razorpayPaymentId", payment.getRazorpayPaymentId());
        response.put("razorpayOrderId", payment.getRazorpayOrderId());
        response.put("amount", payment.getAmount());
        response.put("status", payment.getStatus());
        response.put("message", "Payment verified successfully");
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    @PostMapping("/failure/{razorpayOrderId}")
    public ResponseEntity<Map<String, String>> handlePaymentFailure(
            @PathVariable String razorpayOrderId,
            @RequestParam(required = false) String reason) {
        
        String failureReason = reason != null ? reason : "Payment failed";
        paymentService.handlePaymentFailure(razorpayOrderId, failureReason);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Payment failed and order has been cancelled");
        response.put("razorpayOrderId", razorpayOrderId);
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    
    @GetMapping("/{paymentId}")
    public ResponseEntity<Map<String, Object>> getPayment(@PathVariable Long paymentId) {
        Payment payment = paymentService.getPaymentById(paymentId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", payment.getId());
        response.put("razorpayPaymentId", payment.getRazorpayPaymentId());
        response.put("razorpayOrderId", payment.getRazorpayOrderId());
        response.put("amount", payment.getAmount());
        response.put("status", payment.getStatus());
        response.put("orderId", payment.getOrder().getId());
        
        return ResponseEntity.ok(response);
    }
}

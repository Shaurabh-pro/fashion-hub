package com.fashionHub.dto;

import com.fashionHub.entity.Order;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long id;
    private String userId;
    private String razorpayOrderId;
    private Double totalAmount;
    private String status;
    private List<OrderItemDTO> items;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String shippingAddress;
}

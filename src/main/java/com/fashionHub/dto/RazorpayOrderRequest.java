package com.fashionHub.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RazorpayOrderRequest {
    private Double amount;
    private String currency;
    private String receipt;
}

package com.fashionHub.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartDTO {
    private Long id;
    private String userId;
    private List<CartItemDTO> items;
    private Double totalPrice;
}

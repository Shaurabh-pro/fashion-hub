package com.fashionHub.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemDTO {
    private Long id;
    private ProductDTO product;
    private Integer quantity;
    private Double subtotal;
}

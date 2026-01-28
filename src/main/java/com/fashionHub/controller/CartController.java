package com.fashionHub.controller;

import com.fashionHub.dto.AddToCartRequest;
import com.fashionHub.dto.CartDTO;
import com.fashionHub.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @PostMapping("/add")
    public ResponseEntity<CartDTO> addToCart(@RequestBody AddToCartRequest request) {
        CartDTO cart = cartService.addToCart(request.getUserId(), request.getProductId(), request.getQuantity());
        return new ResponseEntity<>(cart, HttpStatus.CREATED);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<CartDTO> getCart(@PathVariable String userId) {
        CartDTO cart = cartService.getCart(userId);
        return ResponseEntity.ok(cart);
    }
    
    @PutMapping("/{userId}/item/{itemId}")
    public ResponseEntity<CartDTO> updateCartItem(
            @PathVariable String userId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        CartDTO cart = cartService.updateCartItem(userId, itemId, quantity);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping("/{userId}/item/{itemId}")
    public ResponseEntity<CartDTO> removeFromCart(
            @PathVariable String userId,
            @PathVariable Long itemId) {
        CartDTO cart = cartService.removeFromCart(userId, itemId);
        return ResponseEntity.ok(cart);
    }
    
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable String userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}

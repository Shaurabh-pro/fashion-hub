package com.fashionHub.service;

import com.fashionHub.dto.CartDTO;
import com.fashionHub.dto.CartItemDTO;
import com.fashionHub.dto.ProductDTO;
import com.fashionHub.entity.*;
import com.fashionHub.exception.InsufficientStockException;
import com.fashionHub.exception.ResourceNotFoundException;
import com.fashionHub.repository.CartItemRepository;
import com.fashionHub.repository.CartRepository;
import com.fashionHub.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CartItemRepository cartItemRepository;
    
    public CartDTO addToCart(String userId, Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));
        
        if (product.getQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
        }
        
        Cart cart = cartRepository.findByUserId(userId)
            .orElse(Cart.builder().userId(userId).build());
        
        Optional<CartItem> existingItem = cart.getItems().stream()
            .filter(item -> item.getProduct().getId().equals(productId))
            .findFirst();
        
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItem newItem = CartItem.builder()
                .product(product)
                .quantity(quantity)
                .build();
            cart.getItems().add(newItem);
        }
        
        Cart savedCart = cartRepository.save(cart);
        return convertToDTO(savedCart);
    }
    
    public CartDTO getCart(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        return convertToDTO(cart);
    }
    
    public CartDTO updateCartItem(String userId, Long cartItemId, Integer quantity) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        CartItem cartItem = cart.getItems().stream()
            .filter(item -> item.getId().equals(cartItemId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));
        
        if (quantity <= 0) {
            cart.getItems().remove(cartItem);
        } else {
            cartItem.setQuantity(quantity);
        }
        
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    public CartDTO removeFromCart(String userId, Long cartItemId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        
        CartItem cartItem = cart.getItems().stream()
            .filter(item -> item.getId().equals(cartItemId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));
        
        cart.getItems().remove(cartItem);
        Cart updatedCart = cartRepository.save(cart);
        return convertToDTO(updatedCart);
    }
    
    public void clearCart(String userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user: " + userId));
        cart.getItems().clear();
        cartRepository.save(cart);
    }
    
    private CartDTO convertToDTO(Cart cart) {
        return CartDTO.builder()
            .id(cart.getId())
            .userId(cart.getUserId())
            .items(cart.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList()))
            .totalPrice(cart.getTotalPrice())
            .build();
    }
    
    private CartItemDTO convertItemToDTO(CartItem item) {
        return CartItemDTO.builder()
            .id(item.getId())
            .product(ProductDTO.builder()
                .id(item.getProduct().getId())
                .name(item.getProduct().getName())
                .price(item.getProduct().getPrice())
                .imageUrl(item.getProduct().getImageUrl())
                .build())
            .quantity(item.getQuantity())
            .subtotal(item.getSubtotal())
            .build();
    }
}

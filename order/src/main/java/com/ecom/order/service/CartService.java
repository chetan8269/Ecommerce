package com.ecom.order.service;


import com.ecom.order.clients.ProductServiceClient;
import com.ecom.order.clients.UserServiceClient;
import com.ecom.order.dto.CartItemRequest;
import com.ecom.order.dto.ProductResponse;
import com.ecom.order.dto.UserResponse;
import com.ecom.order.model.CartItem;
import com.ecom.order.repository.CartItemRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;

    int attempt = 0;

//    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallBack")
    @Retry(name = "retryBreaker", fallbackMethod = "addToCartFallBack")
    public boolean addToCart(String userId, CartItemRequest request) {
        System.out.println("ATTEMPT COUNT: " + ++attempt);

        ProductResponse productResponse = productServiceClient.getProductDetails(request.getProductId());
        UserResponse userResponse = userServiceClient.getUserDetails(userId);

        if(productResponse==null || productResponse.getStockQuantity()< request.getQuantity()){
            return false;
        }

        if(userResponse==null){
            return false;
        }

        // Look for product
//        Optional<Product> productOpt = productRepository.findById(Long.valueOf(request.getProductId()));
//        if (productOpt.isEmpty())
//            return false;
//
//        Product product = productOpt.get();
//
//        Optional<User> userOpt = userRepository.findById(Long.valueOf(request.getProductId()));
//        if (userOpt.isEmpty())
//            return false;
//
//        User user = userOpt.get();


        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(userId, request.getProductId());
        if (existingCartItem != null) {
            // Update the quantity
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(existingCartItem);
        } else {
            // Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(userId);
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setPrice(BigDecimal.valueOf(1000.00));
            cartItemRepository.save(cartItem);
        }
        return true;
    }

    public boolean addToCartFallBack(String userId, CartItemRequest request, Exception e){
        System.out.println("FALLBACK CALLED");
        return false;
    }


    public boolean deleteItemFromCart(String userId, String productId) {
        CartItem cartItem = cartItemRepository.findByUserIdAndProductId(userId, productId);

        if (cartItem != null){
            cartItemRepository.delete(cartItem);
            return true;
        }
        return false;
    }

    @RateLimiter(name = "rateLimiter", fallbackMethod = "getCartFallBack")
    public List<CartItem> getCart(String userId) {
        return cartItemRepository.findByUserId(userId);
    }

    public List<CartItem> getCartFallBack(String userId, Exception e){
        System.out.println("Cart Fallback called");
        return null;
    }

    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
package com.foodapp.service;

import com.foodapp.dto.CartRequest;
import com.foodapp.entity.CartItem;
import com.foodapp.entity.MenuItem;
import com.foodapp.entity.User;
import com.foodapp.exception.BadRequestException;
import com.foodapp.exception.ResourceNotFoundException;
import com.foodapp.repository.CartItemRepository;
import com.foodapp.repository.MenuItemRepository;
import com.foodapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    public CartItem addToCart(String email, CartRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Menu item not found")
                );

        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new BadRequestException("Quantity must be greater than zero");
        }

        CartItem cartItem = cartItemRepository
                .findByUserAndMenuItemId(user, menuItem.getId())
                .orElse(
                        CartItem.builder()
                                .user(user)
                                .menuItem(menuItem)
                                .quantity(0)
                                .build()
                );

        cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        return cartItemRepository.save(cartItem);
    }

    public List<CartItem> getCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found")
                );

        return cartItemRepository.findByUser(user);
    }

    public void removeItem(Long cartItemId) {

        if (!cartItemRepository.existsById(cartItemId)) {
            throw new ResourceNotFoundException("Cart item not found");
        }

        cartItemRepository.deleteById(cartItemId);
    }

    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }
}

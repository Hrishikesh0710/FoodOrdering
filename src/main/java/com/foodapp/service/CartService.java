package com.foodapp.service;

import com.foodapp.dto.CartRequest;
import com.foodapp.entity.CartItem;
import com.foodapp.entity.MenuItem;
import com.foodapp.entity.User;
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
                .orElseThrow(() -> new RuntimeException("User not found"));

        MenuItem menuItem = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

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
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartItemRepository.findByUser(user);
    }

    public void removeItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }
}

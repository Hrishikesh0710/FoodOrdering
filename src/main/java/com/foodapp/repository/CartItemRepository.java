package com.foodapp.repository;

import com.foodapp.entity.CartItem;
import com.foodapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndMenuItemId(User user, Long menuItemId);

    void deleteByUser(User user);
}

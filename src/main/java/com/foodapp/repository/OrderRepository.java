package com.foodapp.repository;

import com.foodapp.entity.Order;
import com.foodapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
        SELECT DISTINCT o
        FROM Order o
        LEFT JOIN FETCH o.orderItems oi
        LEFT JOIN FETCH oi.menuItem
        WHERE o.user = :user
    """)
    List<Order> findByUserWithItems(User user);
}

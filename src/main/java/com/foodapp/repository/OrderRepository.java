package com.foodapp.repository;

import com.foodapp.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.foodapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface OrderRepository extends JpaRepository<Order, Long> {

	@Query("""
		    SELECT DISTINCT o
		    FROM Order o
		    LEFT JOIN FETCH o.orderItems oi
		    LEFT JOIN FETCH oi.menuItem
		    WHERE o.user = :user
		""")
		Page<Order> findByUserWithItems(User user, Pageable pageable);

		@Query("""
		    SELECT DISTINCT o
		    FROM Order o
		    LEFT JOIN FETCH o.orderItems oi
		    LEFT JOIN FETCH oi.menuItem
		""")
		Page<Order> findAllWithItems(Pageable pageable);

}

package com.shopease.repository;

import com.shopease.model.Cart;
import com.shopease.model.CartItem;
import com.shopease.model.Product;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {


	

	Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

}

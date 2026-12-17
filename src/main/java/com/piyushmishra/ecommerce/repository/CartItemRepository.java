package com.piyushmishra.ecommerce.repository; import com.piyushmishra.ecommerce.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CartItemRepository extends JpaRepository<Shop.CartItem,Long> {
 List<Shop.CartItem> findByCustomer(AppUser c); Optional<Shop.CartItem> findByCustomerAndProduct(AppUser c,Shop.Product p); void deleteByCustomer(AppUser c); }

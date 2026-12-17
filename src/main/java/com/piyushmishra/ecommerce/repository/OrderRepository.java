package com.piyushmishra.ecommerce.repository; import com.piyushmishra.ecommerce.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface OrderRepository extends JpaRepository<Shop.Order,Long> { List<Shop.Order> findByCustomerOrderByPlacedAtDesc(AppUser c); }

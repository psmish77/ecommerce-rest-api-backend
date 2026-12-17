package com.piyushmishra.ecommerce.repository; import com.piyushmishra.ecommerce.model.Shop; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ProductRepository extends JpaRepository<Shop.Product,Long> {
 List<Shop.Product> findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(String n,String c); }

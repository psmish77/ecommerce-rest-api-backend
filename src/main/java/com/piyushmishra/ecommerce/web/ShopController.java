package com.piyushmishra.ecommerce.web;
import com.piyushmishra.ecommerce.model.*; import com.piyushmishra.ecommerce.repository.*; import com.piyushmishra.ecommerce.service.ShopService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.http.*; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api") public class ShopController {
 private final ProductRepository products; private final CartItemRepository cart; private final OrderRepository orders;
 private final UserRepository users; private final ShopService service;
 public ShopController(ProductRepository p,CartItemRepository c,OrderRepository o,UserRepository u,ShopService s){products=p;cart=c;orders=o;users=u;service=s;}
 private AppUser me(Authentication a){return users.findByEmail(a.getName()).orElseThrow(()->new NoSuchElementException("user not found"));}
 public record ProductReq(@NotBlank String name,String description,String category,@NotNull @Positive BigDecimal price,@PositiveOrZero int stock){}
 public record CartReq(@NotNull Long productId,@Positive int quantity){}
 public record StatusReq(@NotNull Shop.OrderStatus status){}
 private Map<String,Object> view(Shop.Product p){return Map.of("id",p.id,"name",p.name,"description",String.valueOf(p.description),"category",String.valueOf(p.category),"price",p.price,"stock",p.stock);}
 private Map<String,Object> view(Shop.Order o){return Map.of("id",o.id,"status",o.status.name(),"total",o.total,"placedAt",o.placedAt.toString(),
  "items",o.items.stream().map(i->Map.of("productId",i.product.id,"name",i.product.name,"quantity",i.quantity,"unitPrice",i.unitPrice)).toList());}
 @GetMapping("/products") List<Map<String,Object>> products(@RequestParam(required=false) String search){
  var list=(search==null||search.isBlank())?products.findAll():products.findByNameContainingIgnoreCaseOrCategoryContainingIgnoreCase(search,search);
  return list.stream().map(this::view).toList(); }
 @GetMapping("/products/{id}") Map<String,Object> product(@PathVariable Long id){return view(products.findById(id).orElseThrow(()->new NoSuchElementException("product not found")));}
 @PreAuthorize("hasRole('ADMIN')") @PostMapping("/products") ResponseEntity<?> create(@Valid @RequestBody ProductReq r){var p=products.save(new Shop.Product(r.name(),r.description(),r.category(),r.price(),r.stock()));return ResponseEntity.status(201).body(view(p));}
 @PreAuthorize("hasRole('ADMIN')") @PutMapping("/products/{id}") Map<String,Object> update(@PathVariable Long id,@Valid @RequestBody ProductReq r){
  var p=products.findById(id).orElseThrow(()->new NoSuchElementException("product not found"));
  p.name=r.name();p.description=r.description();p.category=r.category();p.price=r.price();p.stock=r.stock();return view(products.save(p));}
 @PreAuthorize("hasRole('ADMIN')") @DeleteMapping("/products/{id}") ResponseEntity<?> delete(@PathVariable Long id){products.deleteById(id);return ResponseEntity.noContent().build();}
 @GetMapping("/cart") Map<String,Object> cart(Authentication a){var items=cart.findByCustomer(me(a));
  return Map.of("items",items.stream().map(i->Map.of("productId",i.product.id,"name",i.product.name,"quantity",i.quantity,"unitPrice",i.product.price)).toList(),
   "total",items.stream().map(i->i.product.price.multiply(BigDecimal.valueOf(i.quantity))).reduce(BigDecimal.ZERO,BigDecimal::add));}
 @PostMapping("/cart/items") ResponseEntity<?> add(Authentication a,@Valid @RequestBody CartReq r){var i=service.addToCart(me(a),r.productId(),r.quantity());
  return ResponseEntity.status(201).body(Map.of("productId",i.product.id,"quantity",i.quantity));}
 @DeleteMapping("/cart/items/{productId}") ResponseEntity<?> remove(Authentication a,@PathVariable Long productId){
  var p=products.findById(productId).orElseThrow(()->new NoSuchElementException("product not found"));
  cart.findByCustomerAndProduct(me(a),p).ifPresent(cart::delete); return ResponseEntity.noContent().build();}
 @PostMapping("/orders/checkout") ResponseEntity<?> checkout(Authentication a){return ResponseEntity.status(201).body(view(service.checkout(me(a))));}
 @GetMapping("/orders") List<Map<String,Object>> myOrders(Authentication a){return orders.findByCustomerOrderByPlacedAtDesc(me(a)).stream().map(this::view).toList();}
 @PreAuthorize("hasRole('ADMIN')") @PatchMapping("/orders/{id}/status") Map<String,Object> status(@PathVariable Long id,@Valid @RequestBody StatusReq r){
  var o=orders.findById(id).orElseThrow(()->new NoSuchElementException("order not found")); o.status=r.status(); return view(orders.save(o));}
}

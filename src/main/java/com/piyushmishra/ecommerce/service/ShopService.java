package com.piyushmishra.ecommerce.service;
import com.piyushmishra.ecommerce.model.*; import com.piyushmishra.ecommerce.repository.*;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal; import java.util.*;
@Service public class ShopService {
 private final ProductRepository products; private final CartItemRepository cart; private final OrderRepository orders;
 public ShopService(ProductRepository p,CartItemRepository c,OrderRepository o){products=p;cart=c;orders=o;}
 @Transactional public Shop.CartItem addToCart(AppUser customer,Long productId,int qty){
  if(qty<=0) throw new IllegalStateException("quantity must be positive");
  var product=products.findById(productId).orElseThrow(()->new NoSuchElementException("product not found"));
  var item=cart.findByCustomerAndProduct(customer,product).orElseGet(()->new Shop.CartItem(customer,product,0));
  if(item.quantity+qty>product.stock) throw new IllegalStateException("insufficient stock");
  item.quantity+=qty; return cart.save(item); }
 @Transactional public Shop.Order checkout(AppUser customer){
  var items=cart.findByCustomer(customer);
  if(items.isEmpty()) throw new IllegalStateException("cart is empty");
  var order=new Shop.Order(customer); BigDecimal total=BigDecimal.ZERO;
  for(var item:items){ if(item.quantity>item.product.stock) throw new IllegalStateException("insufficient stock for "+item.product.name);
   item.product.stock-=item.quantity; products.save(item.product);
   order.items.add(new Shop.OrderItem(item.product,item.quantity));
   total=total.add(item.product.price.multiply(BigDecimal.valueOf(item.quantity))); }
  order.total=total; order=orders.save(order); cart.deleteByCustomer(customer); return order; }
}

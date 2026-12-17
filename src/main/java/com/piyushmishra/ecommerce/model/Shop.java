package com.piyushmishra.ecommerce.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant; import java.util.*;
public class Shop {
 @Entity @Table(name="products",indexes={@Index(name="idx_product_name",columnList="name"),@Index(name="idx_product_category",columnList="category")})
 public static class Product {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false) public String name; @Column(length=1000) public String description; public String category;
  @Column(nullable=false,precision=12,scale=2) public BigDecimal price; public int stock;
  protected Product(){} public Product(String n,String d,String c,BigDecimal p,int s){name=n;description=d;category=c;price=p;stock=s;} }
 @Entity @Table(uniqueConstraints=@UniqueConstraint(columnNames={"customer_id","product_id"})) public static class CartItem {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(optional=false) public AppUser customer; @ManyToOne(optional=false) public Product product; public int quantity;
  protected CartItem(){} public CartItem(AppUser c,Product p,int q){customer=c;product=p;quantity=q;} }
 public enum OrderStatus { PLACED, SHIPPED, DELIVERED, CANCELLED }
 @Entity @Table(name="orders",indexes=@Index(name="idx_order_customer",columnList="customer_id")) public static class Order {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(optional=false) public AppUser customer;
  @Enumerated(EnumType.STRING) public OrderStatus status=OrderStatus.PLACED;
  @Column(precision=12,scale=2) public BigDecimal total=BigDecimal.ZERO; public Instant placedAt=Instant.now();
  @OneToMany(cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) public List<OrderItem> items=new ArrayList<>();
  protected Order(){} public Order(AppUser c){customer=c;} }
 @Entity public static class OrderItem {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @ManyToOne(optional=false) public Product product; public int quantity;
  @Column(precision=12,scale=2) public BigDecimal unitPrice;
  protected OrderItem(){} public OrderItem(Product p,int q){product=p;quantity=q;unitPrice=p.price;} }
}

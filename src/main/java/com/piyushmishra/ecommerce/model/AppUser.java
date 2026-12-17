package com.piyushmishra.ecommerce.model;
import jakarta.persistence.*;
@Entity @Table(name="app_users")
public class AppUser {
 public enum Role { CUSTOMER, ADMIN }
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String name;
 @Column(nullable=false,unique=true) private String email;
 @Column(nullable=false) private String password;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
 protected AppUser(){}
 public AppUser(String n,String e,String p,Role r){name=n;email=e;password=p;role=r;}
 public Long getId(){return id;} public String getName(){return name;}
 public String getEmail(){return email;} public String getPassword(){return password;}
 public Role getRole(){return role;}
}

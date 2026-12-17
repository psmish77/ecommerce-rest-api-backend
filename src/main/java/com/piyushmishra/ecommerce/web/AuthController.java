package com.piyushmishra.ecommerce.web;
import com.piyushmishra.ecommerce.model.AppUser; import com.piyushmishra.ecommerce.repository.UserRepository; import com.piyushmishra.ecommerce.security.JwtService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.http.*; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final UserRepository users; private final PasswordEncoder enc; private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,JwtService j){users=u;enc=e;jwt=j;}
 public record Register(@NotBlank String name,@Email @NotBlank String email,@Size(min=6) String password,AppUser.Role role){}
 public record Login(@Email @NotBlank String email,@NotBlank String password){}
 @PostMapping("/register") ResponseEntity<?> register(@Valid @RequestBody Register r){
  if(users.existsByEmail(r.email())) return ResponseEntity.status(409).body(Map.of("error","email already registered"));
  AppUser.Role role=r.role()==null?AppUser.Role.values()[0]:r.role();
  AppUser u=users.save(new AppUser(r.name(),r.email(),enc.encode(r.password()),role));
  return ResponseEntity.status(201).body(Map.of("id",u.getId(),"email",u.getEmail(),"role",u.getRole().name(),"token",jwt.generate(u.getEmail(),u.getRole().name()))); }
 @PostMapping("/login") ResponseEntity<?> login(@Valid @RequestBody Login r){
  var u=users.findByEmail(r.email()).filter(x->enc.matches(r.password(),x.getPassword()));
  return u.<ResponseEntity<?>>map(x->ResponseEntity.ok(Map.of("email",x.getEmail(),"role",x.getRole().name(),"token",jwt.generate(x.getEmail(),x.getRole().name()))))
          .orElseGet(()->ResponseEntity.status(401).body(Map.of("error","invalid credentials"))); }
}

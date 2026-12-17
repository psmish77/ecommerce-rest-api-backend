package com.piyushmishra.ecommerce.security;
import com.piyushmishra.ecommerce.repository.UserRepository;
import jakarta.servlet.*; import jakarta.servlet.http.*; import org.springframework.context.annotation.*; import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component; import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException; import java.util.List;
@Configuration @EnableMethodSecurity public class SecurityConfig {
 @Bean PasswordEncoder encoder(){ return new BCryptPasswordEncoder(); }
 @Bean SecurityFilterChain chain(HttpSecurity h,JwtFilter f) throws Exception {
  return h.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/actuator/**").permitAll().anyRequest().authenticated())
   .addFilterBefore(f,UsernamePasswordAuthenticationFilter.class).build(); }
 @Component static class JwtFilter extends OncePerRequestFilter {
  private final JwtService jwt; private final UserRepository users;
  JwtFilter(JwtService j,UserRepository u){jwt=j;users=u;}
  protected void doFilterInternal(HttpServletRequest r,HttpServletResponse res,FilterChain c) throws ServletException,IOException {
   String h=r.getHeader("Authorization");
   if(h!=null&&h.startsWith("Bearer ")){ try{ users.findByEmail(jwt.email(h.substring(7))).ifPresent(u->
     SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(u.getEmail(),null,List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole()))))); }catch(Exception ignored){} }
   c.doFilter(r,res); }
 }
}

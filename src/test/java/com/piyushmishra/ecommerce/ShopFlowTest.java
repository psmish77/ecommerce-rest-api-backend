package com.piyushmishra.ecommerce;
import org.junit.jupiter.api.Test; import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest; import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
@SpringBootTest @AutoConfigureMockMvc class ShopFlowTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 String token(String email,String role) throws Exception {
  String body=mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"T\",\"email\":\""+email+"\",\"password\":\"secret1\",\"role\":\""+role+"\"}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  return json.readTree(body).get("token").asText(); }
 @Test void productCartCheckoutOrderFlow() throws Exception {
  String admin=token("admin@shop.dev","ADMIN"), customer=token("cust@shop.dev","CUSTOMER");
  String p=mvc.perform(post("/api/products").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"Keyboard\",\"description\":\"Mechanical\",\"category\":\"Electronics\",\"price\":1999.00,\"stock\":5}"))
   .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
  long pid=json.readTree(p).get("id").asLong();
  mvc.perform(post("/api/products").header("Authorization","Bearer "+customer).contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"X\",\"price\":1,\"stock\":1}")).andExpect(status().isForbidden());
  mvc.perform(get("/api/products?search=key").header("Authorization","Bearer "+customer)).andExpect(jsonPath("$[0].name").value("Keyboard"));
  mvc.perform(post("/api/cart/items").header("Authorization","Bearer "+customer).contentType(MediaType.APPLICATION_JSON)
   .content("{\"productId\":"+pid+",\"quantity\":2}")).andExpect(status().isCreated());
  mvc.perform(get("/api/cart").header("Authorization","Bearer "+customer)).andExpect(jsonPath("$.total").value(3998.00));
  mvc.perform(post("/api/orders/checkout").header("Authorization","Bearer "+customer))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PLACED")).andExpect(jsonPath("$.total").value(3998.00));
  mvc.perform(get("/api/products/"+pid).header("Authorization","Bearer "+customer)).andExpect(jsonPath("$.stock").value(3));
  mvc.perform(get("/api/orders").header("Authorization","Bearer "+customer)).andExpect(jsonPath("$[0].items[0].quantity").value(2));
  mvc.perform(post("/api/orders/checkout").header("Authorization","Bearer "+customer)).andExpect(status().isBadRequest()); }
}

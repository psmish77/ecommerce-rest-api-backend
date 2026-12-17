# 🛒 E-Commerce REST API Backend

> Production-style **Java / Spring Boot / MySQL** e-commerce backend with JWT auth, role-based access, products, cart and orders — clean layered architecture, DTO validation and global exception handling.

![Java](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen) ![MySQL](https://img.shields.io/badge/MySQL-8-blue) ![JWT](https://img.shields.io/badge/Auth-JWT-purple) ![Tests](https://img.shields.io/badge/tests-passing-success)

## ✨ Implemented

- 🔐 JWT authentication, BCrypt passwords, `ADMIN` / `CUSTOMER` role-based access control
- 📦 Product catalogue: create/update/delete (admin), list, get, keyword search over name + category
- 🗄️ Indexed product/order tables (`name`, `category`, `customer_id`) for fast search queries
- 🛍️ Per-customer cart with stock validation and running total
- 🧾 Transactional checkout: stock decrement, order + line items with price snapshot, cart cleared
- 📋 Order history and admin order-status updates (`PLACED → SHIPPED → DELIVERED / CANCELLED`)
- ✅ DTO validation, global exception handling, controller → service → repository layers
- 🐬 MySQL profile for real runs, embedded H2 for instant demo/tests

## 🧭 Roadmap (not yet implemented)

- Payments, pagination/sorting, product images, refresh tokens, Docker + CI

## 🚀 Run

```bash
./mvnw spring-boot:run                      # H2 demo mode, zero setup
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql   # MySQL (DB_URL/DB_USER/DB_PASS env)
./mvnw test                                 # full flow test: auth → product → cart → checkout → stock
```

## 🔌 API

| Method | Endpoint | Role | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` · `/api/auth/login` | public | Get JWT |
| GET | `/api/products?search=` · `/api/products/{id}` | any | Browse / search |
| POST/PUT/DELETE | `/api/products[/{id}]` | ADMIN | Manage catalogue |
| GET/POST/DELETE | `/api/cart` · `/api/cart/items[/{productId}]` | customer | View / add / remove |
| POST | `/api/orders/checkout` | customer | Place order from cart |
| GET | `/api/orders` | customer | My order history |
| PATCH | `/api/orders/{id}/status` | ADMIN | Update order status |

```bash
TOKEN=$(curl -s -X POST localhost:8080/api/auth/register -H 'Content-Type: application/json' \
  -d '{"name":"Piyush","email":"p@test.dev","password":"secret1","role":"CUSTOMER"}' | jq -r .token)
curl localhost:8080/api/products -H "Authorization: Bearer $TOKEN"
```

## 👤 Author

**Piyush Mishra** — final-year B.Tech CSE (2027), Nagpur · [GitHub](https://github.com/psmish77) · [LinkedIn](https://www.linkedin.com/in/piyush-mishra-a4212b2a5) · [Portfolio](https://psmish77.github.io/Portfolio/)

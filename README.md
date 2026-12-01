# E-Commerce Microservices Platform

Java 21 aur Spring Boot par bana learning project. Is repo mein **11 runnable applications** hain: 3 infrastructure apps (Config Server, Eureka, API Gateway) aur 8 business services. Gateway par **34 unique HTTP method + path API endpoints** hain; Postman collection mein search ka alag example mila kar **35 requests** hain.

## Sabse pehle kya start karein

Sab apps MySQL aur Java 21 ki zarurat rakhte hain. Start karne ka order **inter-dependent services** ko follow karein:

1. **Config Server** - port `8888`
2. **Eureka Server** - port `8761`
3. **Business services** - Auth, Product, Inventory, Cart, User, Payment, Notification aur Order
4. **API Gateway** - port `8080` (sabse aakhri)

MySQL start hone ke baad project ki sabhi applications ko alag PowerShell terminal mein chalayein. Har service ke liye database automatically created hoga; names `auth_db`, `product_db`, `cart_db`, `order_db`, `inventory_db`, `payment_db`, `notification_db` aur `user_db` hain.

Puri application ke public entry point ka URL:

```text
http://localhost:8080
```

Eureka dashboard aur individual applications ke URLs:

```text
Eureka:          http://localhost:8761
Config Server:   http://localhost:8888
API Gateway:     http://localhost:8080
Auth:            http://localhost:8081
Product:         http://localhost:8082
Order:           http://localhost:8083
Inventory:       http://localhost:8084
Payment:         http://localhost:8085
Cart:            http://localhost:8086
Notification:    http://localhost:8087
User:            http://localhost:8088
```

> API testing ke liye aam taur par **Gateway URL** `http://localhost:8080` use karein. Individual service URLs seedha service testing ke liye hain aur Gateway-level JWT/role check ke bina chal sakte hain.

## Services aur ports

| Application | Port | Local URL | Kaam |
|---|---:|---|---|
| API Gateway | 8080 | `http://localhost:8080` | API requests ka single entry point |
| Eureka Server | 8761 | `http://localhost:8761` | Service discovery dashboard |
| Config Server | 8888 | `http://localhost:8888` | Shared local configuration |
| Auth Service | 8081 | `http://localhost:8081` | Register, login, JWT |
| Product Service | 8082 | `http://localhost:8082` | Product catalog |
| Order Service | 8083 | `http://localhost:8083` | Cart se order banana, status |
| Inventory Service | 8084 | `http://localhost:8084` | Stock |
| Payment Service | 8085 | `http://localhost:8085` | Mock payment/refund |
| Cart Service | 8086 | `http://localhost:8086` | Shopping cart |
| Notification Service | 8087 | `http://localhost:8087` | Notification records |
| User Service | 8088 | `http://localhost:8088` | User profile |

App ke API calls ke liye aam taur par Gateway URL use karein: `http://localhost:8080`. Direct service URLs local development ke liye hain; Gateway par JWT authorization apply hoti hai.

## Local setup aur services start karna

Zaroorat: Java 21, Maven, aur MySQL. MySQL chala kar har service ke liye database banane ki permission wale account ki details environment variables mein dein. Services alag processes/terminal windows mein chalte hain.

Windows PowerShell example:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
# Auth aur Gateway dono mein same secret use hona chahiye
$env:JWT_SECRET="your-base64url-encoded-secret"
```

Har application apne default MySQL URL aur database name use karti hai, isliye `DB_URL` normally set karne ki zarurat nahi. Agar remote MySQL use karna ho, har service ke `application.properties` mein `${DB_URL:...}` ke default ko replace karne ke liye **service ka database URL sahit** `DB_URL` dein. Local configuration `ddl-auto=update` use karti hai.

Pehle infrastructure aur phir dependent services start karein. Har command ek alag terminal mein chala kar process ko chalta rehne dein:

```powershell
mvn -f infrastructure/config-server/pom.xml spring-boot:run
mvn -f infrastructure/eureka-server/pom.xml spring-boot:run
mvn -f services/auth-service/pom.xml spring-boot:run
mvn -f services/product-service/pom.xml spring-boot:run
mvn -f services/inventory-service/pom.xml spring-boot:run
mvn -f services/cart-service/pom.xml spring-boot:run
mvn -f services/user-service/pom.xml spring-boot:run
mvn -f services/payment-service/pom.xml spring-boot:run
mvn -f services/notification-service/pom.xml spring-boot:run
mvn -f services/order-service/pom.xml spring-boot:run
mvn -f infrastructure/api-gateway/pom.xml spring-boot:run
```

Eureka dashboard `http://localhost:8761` par registered services check karein. Gateway last mein start karein, jab services register ho chuki hon. Maven wrapper generated business modules mein maujood nahi hai, isliye installed Maven (`mvn`) use karein.

## API request mein headers aur token

JSON body bhejne wale requests mein ye header dein:

```http
Content-Type: application/json
```

Register, Login aur Refresh public hain. Baaki API requests ke liye pehle login/register response se `accessToken` lein aur header dein:

```http
Authorization: Bearer <accessToken>
```

Admin-only requests ke liye ADMIN user ka token use karein. Gateway ADMIN role check karta hai: product create/update/delete, inventory mutation, sabhi orders/status update, refunds aur notification endpoints. Normal user apna cart/profile/order access karta hai.

## PowerShell se basic API flow

Niche complete customer flow hai. Login ke baad token environment variable mein save hota hai aur baad ke requests mein automatically use hota hai.

```powershell
$baseUrl = "http://localhost:8080"

# 1. Register
$registerBody = @{
    email = "student@example.com"
    password = "Student123!"
} | ConvertTo-Json

$register = Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/auth/register" `
    -ContentType "application/json" `
    -Body $registerBody

$accessToken = $register.accessToken

# 2. Profile create/update
$profileBody = @{
    fullName = "Demo Student"
    phone = "9999999999"
    address = "Bengaluru"
} | ConvertTo-Json

$headers = @{ Authorization = "Bearer $accessToken" }

Invoke-RestMethod `
    -Method Put `
    -Uri "$baseUrl/api/users/student@example.com" `
    -Headers $headers `
    -ContentType "application/json" `
    -Body $profileBody

# 3. Product catalog dekhein
Invoke-RestMethod -Uri "$baseUrl/api/products" -Headers $headers

# 4. Apne cart mein item add karein
# productId aur unitPrice pehle admin-created product se lein
$cartBody = @{
    productId = 1
    quantity = 2
    unitPrice = 25.00
} | ConvertTo-Json

Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/cart/student@example.com/items" `
    -Headers $headers `
    -ContentType "application/json" `
    -Body $cartBody

# 5. Checkout se order banayein
$order = Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/orders?userId=student@example.com" `
    -Headers $headers

# 6. Mock payment
$paymentBody = @{
    orderId = $order.id
    amount = 50.00
    simulateFailure = $false
} | ConvertTo-Json

Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/payments" `
    -Headers $headers `
    -ContentType "application/json" `
    -Body $paymentBody
```

Customer flow se pehle admin product aur stock create karna hoga. Product aur stock admin token ke saath bhejein:

```powershell
$adminHeaders = @{ Authorization = "Bearer $adminToken" }

$productBody = @{
    name = "Demo Product"
    description = "Student demo product"
    category = "Learning"
    price = 25.00
    imageUrl = "https://example.com/product.png"
    status = "ACTIVE"
} | ConvertTo-Json

$product = Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/products" `
    -Headers $adminHeaders `
    -ContentType "application/json" `
    -Body $productBody

Invoke-RestMethod `
    -Method Post `
    -Uri "$baseUrl/api/inventory/$($product.id)/stock?quantity=20" `
    -Headers $adminHeaders
```

URL mein `{productId}`, `{userId}`, `{orderId}`, `{email}` placeholders ko actual value se replace karein. `?quantity=2` ya `?status=CONFIRMED` query parameters hain, JSON body nahi.

### Authentication APIs

| Method | Gateway URL | Headers/body | Access |
|---|---|---|---|
| POST | `/api/auth/register` | JSON: `{"email":"student@example.com","password":"Student123!"}` | Public; password kam se kam 8 chars |
| POST | `/api/auth/login` | JSON: `{"email":"student@example.com","password":"Student123!"}` | Public |
| POST | `/api/auth/refresh` | JSON: `{"refreshToken":"<refreshToken>"}` | Public; refresh token rotate hota hai |
| POST | `/api/auth/logout` | Bearer + JSON: `{"refreshToken":"<refreshToken>"}` | Refresh token revoke karta hai |
| GET | `/api/auth/me` | Bearer; body nahi | Current login user |

Successful login/register response se access aur refresh token milte hain. Register se `USER` role banta hai. Demo ADMIN banane ke liye account register karke MySQL ke `auth_db` mein chalayein:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

Admin account se dobara login karein aur response ka token `$adminToken` variable mein save karein:

```powershell
$adminLoginBody = @{
    email = "admin@example.com"
    password = "Admin123!"
} | ConvertTo-Json

$adminLogin = Invoke-RestMethod `
    -Method Post `
    -Uri "http://localhost:8080/api/auth/login" `
    -ContentType "application/json" `
    -Body $adminLoginBody

$adminToken = $adminLogin.accessToken
```

### Product APIs

In sabka base URL `http://localhost:8080` hai.

| Method | Path | Headers/body |
|---|---|---|
| GET | `/api/products` | Public; body nahi |
| GET | `/api/products?search=Demo&category=Learning` | Public; dono filters optional hain |
| GET | `/api/products/{productId}` | Public; body nahi |
| POST | `/api/products` | Bearer ADMIN + JSON (neeche) |
| PUT | `/api/products/{productId}` | Bearer ADMIN + wahi product JSON |
| DELETE | `/api/products/{productId}` | Bearer ADMIN; body nahi |

```json
{
  "name": "Demo Product",
  "description": "Student demo product",
  "category": "Learning",
  "price": 25.00,
  "imageUrl": "https://example.com/product.png",
  "status": "ACTIVE"
}
```

### Inventory APIs

| Method | Path | Headers/body |
|---|---|---|
| GET | `/api/inventory/{productId}` | Bearer; body nahi |
| POST | `/api/inventory/{productId}/stock?quantity=20` | Bearer ADMIN; query `quantity` |
| PUT | `/api/inventory/{productId}/stock?quantity=20` | Bearer ADMIN; query mein naya total stock |
| POST | `/api/inventory/{productId}/reduce?quantity=1` | Bearer ADMIN; query `quantity` |
| POST | `/api/inventory/{productId}/increase?quantity=1` | Bearer ADMIN; query `quantity` |

Inventory endpoints par JSON body nahi bhejni. `POST .../stock` existing stock mein quantity jodta hai; `PUT .../stock` stock ko quantity par set karta hai.

### User profile APIs

| Method | Path | Headers/body |
|---|---|---|
| GET | `/api/users/{email}` | Bearer; apna email, body nahi |
| PUT | `/api/users/{email}` | Bearer; apna email + JSON |

```json
{"fullName":"Demo Student","phone":"9999999999","address":"Bengaluru"}
```

### Cart APIs

| Method | Path | Headers/body |
|---|---|---|
| GET | `/api/cart/{userId}` | Bearer; apna userId, body nahi |
| GET | `/api/cart/{userId}/total` | Bearer; apna userId, body nahi |
| POST | `/api/cart/{userId}/items` | Bearer + JSON (neeche) |
| PUT | `/api/cart/{userId}/items/{productId}?quantity=3` | Bearer; quantity query mein total quantity |
| DELETE | `/api/cart/{userId}/items/{productId}` | Bearer; body nahi |
| DELETE | `/api/cart/{userId}` | Bearer; poora cart clear, body nahi |

```json
{"productId":1,"quantity":2,"unitPrice":25.00}
```

`userId` registration/login response ka email hota hai. Cart endpoint ke liye usi account ka Bearer token dein. Cart add mein price request se aata hai; checkout par Order Service Product Service se current price leta hai.

### Order APIs

| Method | Path | Headers/body |
|---|---|---|
| POST | `/api/orders?userId={userId}` | Bearer; cart se order banta hai, body nahi |
| GET | `/api/orders/mine/{userId}` | Bearer; apne orders, body nahi |
| GET | `/api/orders/{orderId}` | Bearer; apna order ya ADMIN, body nahi |
| POST | `/api/orders/{orderId}/cancel` | Bearer; apna order ya ADMIN, body nahi |
| GET | `/api/orders` | Bearer ADMIN; sab orders, body nahi |
| PUT | `/api/orders/{orderId}/status?status=CONFIRMED` | Bearer ADMIN; query status, body nahi |

Valid status: `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`. Order create karne se pehle product, stock aur cart set up karein. Checkout par inventory reduce hoti hai aur cart clear hota hai.

### Payment APIs (mock)

| Method | Path | Headers/body |
|---|---|---|
| POST | `/api/payments` | Bearer + JSON (neeche) |
| GET | `/api/payments/order/{orderId}` | Bearer; body nahi |
| POST | `/api/payments/order/{orderId}/refund` | Bearer ADMIN; body nahi |

```json
{"orderId":1,"amount":50.00,"simulateFailure":false}
```

Ye demo/mock payment hai; real payment provider se transaction nahi karta. Ek order par doosra payment create karne par conflict aata hai.

### Notification APIs

| Method | Path | Headers/body |
|---|---|---|
| POST | `/api/notifications` | Bearer ADMIN + JSON (neeche) |
| GET | `/api/notifications/user/{userId}` | Bearer ADMIN; body nahi |

```json
{"userId":"student@example.com","type":"ORDER_CONFIRMATION","message":"Your order has been received."}
```

Notification service record save karke console mein message print karta hai; email/SMS delivery configured nahi hai.

## Postman se API chalana

1. Postman mein `postman/Ecommerce-Platform.postman_collection.json` aur `postman/Ecommerce-Local.postman_environment.json` import karein.
2. `Ecommerce Local` environment select karein. Iska `baseUrl` `http://localhost:8080` hai.
3. Pehle Register ya Login request chalayein. Collection access token, refresh token aur `userId` variables mein save karti hai.
4. Admin-only requests ke liye admin account register karke DB mein role `ADMIN` karein, phir admin se Login chalayein; collection `adminToken` save karti hai. Admin folder ke requests mein `adminToken` lagayein.
5. Checkout flow: Admin Create Product → Admin Add Stock → customer Add Product to Cart → Create Order from Cart → Get Order → Initiate Mock Payment.

Postman collection mein har request ke example body, query params aur auth configuration di hui hai.

## Project scope

Services Eureka se discover hoti hain aur Gateway `lb://service-name` routing karta hai. Order Service checkout ke liye Cart, Product aur Inventory ko synchronous HTTP/Feign calls karta hai. Redis, RabbitMQ, Kafka, analytics aur actual payment/email integration is baseline mein implemented nahi hain; ye learning roadmap ke agle topics hain. Checkout compensation basic hai, distributed transaction ya production-grade retry/idempotency nahi.

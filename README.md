# ElectroShop

ElectroShop is a Spring Boot 3 REST API for a simple electronics shop. It supports JWT authentication, admin/customer roles, categories, products with multiple uploaded images, carts, orders, stock checks, soft delete, validation, Swagger UI, and unified JSON responses.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Data JPA, Hibernate, MySQL
- Spring Security, JWT
- Lombok, MapStruct, Bean Validation
- springdoc-openapi Swagger UI
- Maven

## Database

Create the MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS electroshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Or run `database.sql`. The app uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created automatically on startup.

## Configuration

Edit `src/main/resources/application.yml` if your MySQL account is different:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/electroshop?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: root
app:
  jwt:
    secret: change-to-a-long-base64-secret
  upload-dir: uploads
```

Do not use the sample JWT secret in production.

## Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Test Accounts

The application creates these accounts on startup:

- Admin: `admin@electroshop.local` / `Admin@123`
- Customer: `customer@electroshop.local` / `Customer@123`

## Main APIs

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/admin/categories`
- `PUT /api/v1/admin/categories/{id}`
- `DELETE /api/v1/admin/categories/{id}`
- `GET /api/v1/categories`
- `POST /api/v1/admin/products`
- `PUT /api/v1/admin/products/{id}`
- `DELETE /api/v1/admin/products/{id}`
- `GET /api/v1/products`
- `GET /api/v1/products/{id}`
- `GET /api/v1/products/search?keyword=&categoryId=&minPrice=&maxPrice=&page=&size=&sort=`
- `POST /api/v1/cart/items`
- `GET /api/v1/cart`
- `PUT /api/v1/cart/items/{cartItemId}`
- `DELETE /api/v1/cart/items/{cartItemId}`
- `POST /api/v1/orders`
- `GET /api/v1/orders/my-orders`
- `GET /api/v1/admin/orders`
- `PUT /api/v1/admin/orders/{orderId}/status`

## Upload Product Images

Admin product create/update endpoints use `multipart/form-data`.

In Swagger or Postman:

- Add `Authorization: Bearer <admin-token>`.
- Set part `product` as JSON with content type `application/json`.
- Add one or more `images` file parts.

Example `product` part:

```json
{
  "name": "Laptop Pro 14",
  "description": "High performance laptop",
  "price": 25000000,
  "stockQuantity": 15,
  "categoryId": 1
}
```

Images are stored in the configured `uploads` folder and served at `/uploads/{fileName}`.

## Suggested API Test Order

1. Login as admin and copy the JWT token.
2. Create a category.
3. Create products with multipart image uploads.
4. Query products and product detail as public APIs.
5. Login as customer and copy the JWT token.
6. Add products to cart, view cart, update quantity, and remove items.
7. Create an order from the cart.
8. View customer order history.
9. Login as admin, list all orders, and update order status through `PENDING -> CONFIRMED -> SHIPPING -> DELIVERED` or cancel before delivery.

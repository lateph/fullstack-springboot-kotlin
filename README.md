# Product Management System

A modern fullstack web application for managing products and variants, built with Spring Boot, Kotlin, and HTMX.

![Application Screenshot](ss.png)

## Tech Stack

- **Backend:** Spring Boot 3.4.0, Kotlin
- **Database:** PostgreSQL 16 with Flyway migrations
- **Frontend:** HTMX 1.9.10, Thymeleaf templates
- **Styling:** Web Awesome Design System (v3.0.0-beta.6)
- **Build Tool:** Gradle (Kotlin DSL)

## Features

- **Automated Product Sync:** Scheduled job fetches products from external API on startup
- **Product Management:** Create, read, update, and delete products with variants
- **Multi-Variant Support:** Each product can have multiple variants (color, size, etc.)
- **Live Search:** Real-time product search with debouncing
- **View Variants:** Beautiful card-based grid modal showing all product variants with images
- **Bulk Edit:** Edit all product variants simultaneously in a single table view
- **Web Awesome UI:** Modern, accessible component library with semantic design tokens
- **Server-Side Rendering:** No JavaScript framework required, pure HTMX for dynamic updates

## Prerequisites

- Java 17 or higher
- PostgreSQL 16
- Gradle 8.x (or use included wrapper)

## Database Setup

1. Create PostgreSQL database:
```bash
createdb productdb
```

2. Update `src/main/resources/application.properties` if needed:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/productdb
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Running the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## Database Schema

### Products Table
- `id` (BIGINT, PK)
- `title`, `handle`, `vendor`, `product_type`
- `created_at`, `updated_at`

### Variants Table
- `id` (BIGINT, PK)
- `product_id` (FK to products)
- `title`, `sku`, `price`, `compare_at_price`
- `option1`, `option2` (color, size)
- `image_url`, `available`
- `created_at`

## API Endpoints

### REST API (JSON)
- `GET /api/products` - List all products
- `GET /api/products/{id}` - Get single product
- `POST /api/products` - Create product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products/search?q={query}` - Search products

### HTMX Endpoints (HTML fragments)
- `GET /htmx/products` - Product table rows
- `GET /htmx/products/{id}/edit` - Edit form
- `GET /htmx/products/{id}/variants` - Variant details
- `POST /htmx/products` - Create product
- `PUT /htmx/products/{id}` - Update product
- `DELETE /htmx/products/{id}` - Delete product
- `GET /htmx/products/search?q={query}` - Search results

## Project Structure

```
src/
├── main/
│   ├── kotlin/com/fullstack/productmanagement/
│   │   ├── config/          # Database configuration
│   │   ├── controller/      # REST & HTMX controllers
│   │   ├── dto/             # Data transfer objects
│   │   ├── model/           # Domain models
│   │   ├── repository/      # JdbcClient repositories
│   │   └── service/         # Business logic & scheduled jobs
│   └── resources/
│       ├── db/migration/    # Flyway SQL migrations
│       ├── templates/       # Thymeleaf templates
│       │   └── fragments/   # Reusable HTML fragments
│       └── application.properties
```

## Development

The application uses Spring Boot DevTools for automatic restart on code changes.

### Running Tests
```bash
./gradlew test
```

### Building JAR
```bash
./gradlew build
```

## Key Features Explained

### Live Search
Type in the search box to filter products instantly. Uses HTMX with 500ms debounce for optimal performance.

### Multi-Variant Editing
Click "Edit" on any product to update all variants at once in a scrollable table. Changes are tracked by variant ID.

### View All Variants
Click the variant count badge to see all product variants in a large, responsive grid modal with images, pricing, and availability status.

### Delete Confirmation
Custom modal dialog confirms deletion before removing products. Cascading delete removes associated variants automatically.

## License

This project was created as a fullstack developer assessment.

---

Built with Spring Boot, Kotlin, and HTMX

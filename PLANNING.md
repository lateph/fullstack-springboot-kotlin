# Fullstack Developer Test - Planning Document

## Project Overview
Spring Boot + Kotlin application with HTMX/Thymeleaf frontend for product management.

**Tech Stack:**
- Spring Boot & Kotlin
- Postgres
- Flyway migrations
- HTMX & Thymeleaf (SSR)
- Web Awesome components
- JdbcClient for DB access
- Gradle (Kotlin DSL)

## Phase 1: Project Setup

### 1.1 Initial Setup
- [x] Create Spring Boot project with latest dependencies
- [x] Configure Gradle (build.gradle.kts) with Kotlin DSL
- [x] Set up Postgres database connection
- [ ] Verify running on latest JVM (show in project settings)
- [x] Initialize Git repository

### 1.2 Database Setup
- [x] Design database schema (2-table approach: products + variants)
- [x] Create Flyway migration for initial table setup
- [x] Select 3-5 key fields to store from API response
- [x] Verify database tables created successfully

### 1.3 Development Tools Setup
- [ ] Configure IntelliJ Ultimate (EAP if needed)
- [ ] Set up built-in DB client for Postgres
- [ ] Configure HTTP client for API testing
- [ ] Verify all tools are latest versions

## Phase 2: Backend Development

### 2.1 Scheduled Job
- [x] Create @Scheduled job to fetch products from https://famme.no/products.json
- [x] Set initialDelay=0 for immediate execution at startup
- [x] Limit to 50 products (API returned 30 products)
- [x] Handle product variants (FK relationships)
- [x] Save selected fields to database
- [x] Verify data saved correctly (30 products, 453 variants)

### 2.2 API Endpoints

**REST API (JSON):**
- [x] GET /api/products - List all products with variants
- [x] GET /api/products/{id} - Get single product with variants
- [x] POST /api/products - Create new product with variants
- [x] PUT /api/products/{id} - Update existing product
- [x] DELETE /api/products/{id} - Delete product
- [x] GET /api/products/search?q={query} - Search products

**HTMX Endpoints (HTML fragments):**
- [x] GET /htmx/products - Return product table rows
- [x] POST /htmx/products - Add product and return updated table
- [x] GET /htmx/products/search?q={query} - Return filtered table rows
- [x] DELETE /htmx/products/{id} - Delete and return updated table

**Testing:**
- [x] Verify all REST endpoints (tested with curl)
- [x] Created api-test.http file for IntelliJ HTTP client
- [x] Test HTMX endpoints (tested with curl)

## Phase 3: Frontend Development

### 3.1 Main Page Layout
- [x] Create Thymeleaf template with header
- [x] Add "Load Products" button (Font Awesome icons)
- [x] Create product table structure
- [x] Style table with modern CSS (gradient header, cards, badges)

### 3.2 HTMX Integration
- [x] Implement HTMX button to load products (no page reload)
- [x] Implement HTMX search (live search as you type)
- [x] Implement HTMX delete with confirmation
- [x] Create HTMX form to add new product (modal with dialog)
- [x] Test all HTMX interactions (fully functional)
- [x] **Completed:** Edit form now supports updating all variants

## Phase 4: AI-Generated Features

### 4.1 Search Feature
- [x] Search box integrated into main page
- [x] Implement active search (updates as you type with 500ms delay)
- [x] Use HTMX for dynamic table updates
- [x] Backend search queries product title, vendor, type, and handle
- [x] **Manual Improvement:** Added loading indicator with spinning icon
- [x] **Manual Improvement:** Added clear button to reset search
- [x] **Manual Improvement:** Extended search to include handle field

### 4.2 Update Product Feature
- [x] Add "Edit" link on main product page
- [x] Create update product modal with HTMX
- [x] Implement update endpoint
- [x] Fixed checkbox issue (available field)
- [x] Fixed variant update logic (was only updating product fields)
- [x] **Completed:** Implemented multi-variant editing with table layout
- [x] **Manual Improvement:** Edit form shows all variants in scrollable table
- [x] **Manual Improvement:** Each variant editable inline with preserved images
- [x] **Manual Improvement:** Backend matches variants by ID for reliable updates

### 4.3 Delete Product Feature
- [x] Add delete button to product rows
- [x] Create delete endpoint
- [x] Cascading delete removes associated variants (FK constraint)
- [x] **Manual Improvement:** Replaced basic hx-confirm with custom modal dialog
- [x] **Manual Improvement:** Better UX with red gradient header and warning message
- [x] **Manual Improvement:** Shows product name in confirmation
- [x] **Manual Improvement:** Smooth row removal animation

### 4.4 Custom Feature - View All Variants
- [x] Decided on feature: View all product variants with images and details
- [x] Created variant details modal with HTMX integration
- [x] Implemented card-based layout with variant images
- [x] Added "View (N)" button showing variant count
- [x] Display variant details: title, price, sale badge, options, SKU, availability
- [x] Responsive grid layout with proper image handling
- [x] **AI-Generated:** Initial modal structure and HTMX endpoint
- [x] **Manual Improvement:** Enhanced card styling with badges and icons
- [x] **Manual Improvement:** Added variant numbering and image placeholders

## Phase 5: Web Awesome Migration & Final Polish

### 5.1 Migrate to Web Awesome Components
- [x] Add Web Awesome library to project (CDN: webawesome.com v1.0.0-alpha.64)
- [x] Replace plain buttons with `<wa-button>` components
- [x] **Decision:** Keep HTML5 `<dialog>` elements (work better with HTMX than wa-dialog)
- [x] **Decision:** Keep standard `<input>` elements (wa-input adds complexity with forms/HTMX)
- [x] Migrated all buttons across: index.html, product-rows.html, edit-product-form.html
- [x] Verified components render and function correctly

**Migration Notes:**
- Web Awesome buttons (wa-button) implemented with variants: brand, success, danger, neutral
- HTML5 dialogs retained for better HTMX compatibility and simpler implementation
- Standard form inputs retained to avoid form submission complications
- This hybrid approach uses Web Awesome where beneficial while keeping standard HTML where appropriate

### 5.2 Documentation & Testing
- [x] Create README.md with project documentation
- [ ] Verify all HTMX interactions work correctly
- [ ] Test scheduled job execution and data synchronization
- [ ] Final QA testing of all features

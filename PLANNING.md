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

### 4.4 Custom Feature (Choose One)
- [ ] Decide on feature (ideas: bulk operations, export to CSV, product categories, etc.)
- [ ] Generate with AI
- [ ] Review and improve code
- [ ] Document choice and implementation

## Phase 5: Testing & Documentation

### 5.1 Testing
- [ ] Test all endpoints via IntelliJ HTTP client
- [ ] Verify scheduled job execution
- [ ] Test all HTMX interactions
- [ ] Verify Web Awesome components rendering
- [ ] Database validation via IntelliJ DB client

### 5.2 Git & Version Control
- [ ] Commit initial setup
- [ ] Commit each major feature separately
- [ ] Track AI-generated changes via git diff
- [ ] Push to public GitHub repository

### 5.3 Loom Recording
- [ ] Record code walkthrough
- [ ] Demonstrate working web app
- [ ] Show scheduled job execution
- [ ] Explain database schema decisions
- [ ] Demo all HTMX features
- [ ] Show IntelliJ tools usage (DB client, HTTP client, Git)
- [ ] Show project settings (latest JVM)
- [ ] Explain AI collaboration approach

## Key Considerations

### Database Design
- **Decision:** 2-table approach (products + variants) with foreign keys

**Products Table:**
- id (BIGINT, PK)
- title (VARCHAR)
- handle (VARCHAR)
- vendor (VARCHAR)
- product_type (VARCHAR)
- created_at (TIMESTAMP)
- updated_at (TIMESTAMP)

**Variants Table:**
- id (BIGINT, PK)
- product_id (BIGINT, FK)
- title (VARCHAR)
- sku (VARCHAR)
- price (DECIMAL)
- compare_at_price (DECIMAL)
- option1 (VARCHAR) -- color
- option2 (VARCHAR) -- size
- image_url (VARCHAR) -- variant image
- available (BOOLEAN)
- created_at (TIMESTAMP)

### Fields to Store (Key fields from API)
1. Product ID & Title
2. Variant Price & Availability
3. Options (Color/Size)
4. Image URL per variant
5. SKU & Vendor info

### Web Awesome Components to Use
- Buttons (wa-button)
- Dialog (wa-dialog)
- Input fields (wa-input)
- Table styling with design tokens

### AI Tool Choice
- [ ] Claude Code (recommended for IDE integration)
- [ ] JetBrains Junie
- [ ] OpenAI Codex
- [ ] Other (specify)

## Deliverables Checklist

- [ ] Working Spring Boot application
- [ ] Public GitHub repository
- [ ] All features implemented and tested
- [ ] Loom recording with code explanation
- [ ] Clean git history showing AI contributions
- [ ] Proper use of Web Awesome components
- [ ] HTMX for all dynamic updates
- [ ] Latest tooling versions demonstrated

## Known Issues & Future Improvements

### Variant Management Limitation
**Current State:**
- Add Product form only creates one variant per product
- ~~Edit Product form only updates the first variant~~ **FIXED**: Now updates all variants
- Products fetched from API have multiple variants (up to 15+ per product)
- Edit form displays all variants in a scrollable table

**Completed Improvements:**
- ✅ Edit form shows all variants in table format
- ✅ All variants editable with single submit
- ✅ Variants matched by ID for reliable updates
- ✅ Image URLs preserved during updates

**Remaining Future Enhancements:**
- [ ] Add Product form: Support creating multiple variants at once
- [ ] Add dynamic variant add/remove functionality
- [ ] Add variant-specific delete actions
- [ ] Consider using JavaScript for richer UX (drag-to-reorder, etc.)

## Notes
- Focus on code quality over quantity
- Show mastery of IntelliJ tools during Loom
- Explain AI collaboration process clearly
- Highlight manual improvements over AI code

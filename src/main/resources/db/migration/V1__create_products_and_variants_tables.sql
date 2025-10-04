-- Create products table
CREATE TABLE products (
    id BIGINT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    handle VARCHAR(255),
    vendor VARCHAR(100),
    product_type VARCHAR(100),
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Create variants table
CREATE TABLE variants (
    id BIGINT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    title VARCHAR(255),
    sku VARCHAR(100),
    price DECIMAL(10, 2) NOT NULL,
    compare_at_price DECIMAL(10, 2),
    option1 VARCHAR(50),
    option2 VARCHAR(50),
    image_url VARCHAR(500),
    available BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_variants_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Create index on product_id for faster joins
CREATE INDEX idx_variants_product_id ON variants(product_id);

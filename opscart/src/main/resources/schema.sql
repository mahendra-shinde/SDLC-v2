-- Schema for Order and Promotion models
CREATE TABLE IF NOT EXISTS promotions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    discount_rate DECIMAL(19,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    total DECIMAL(19,2) NOT NULL,
    final_price DECIMAL(19,2) NOT NULL,
    promo_code VARCHAR(30),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Sample data for promotions
INSERT INTO promotions (discount_rate) VALUES (0.10);
INSERT INTO promotions (discount_rate) VALUES (0.20);

-- Sample orders
INSERT INTO orders (total, final_price, promo_code, status, created_at) VALUES
  (100.00, 90.00, 'PROMO10', 'CREATED', NOW()),
  (200.00, 160.00, 'PROMO20', 'COMPLETED', NOW());

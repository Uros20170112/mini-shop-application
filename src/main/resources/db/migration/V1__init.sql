CREATE TABLE products (
      id BIGSERIAL PRIMARY KEY,
      name VARCHAR(255) NOT NULL,
      description TEXT,
      category VARCHAR(120),
      price NUMERIC(12,2) NOT NULL,
      stock INT NOT NULL DEFAULT 0,
      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
      updated_at TIMESTAMP
);

INSERT INTO products (name, description, category, price, stock)
VALUES
    ('Widget A','Basic widget','widgets', 9.99, 100),
    ('Widget B','Premium widget','widgets', 19.99, 50),
    ('Gadget X','Cool gadget','gadgets', 29.99, 20);

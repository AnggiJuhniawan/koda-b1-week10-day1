INSERT INTO products (
    name,
    price,
    stock
)

SELECT
    seed.name,
    seed.price,
    seed.stock
FROM (
    VALUES
        ('Keyboard', 30000.00, 5),
        ('Mouse', 20000.00, 55),
        ('Camera', 10000.00, 15)
) AS seed(name, price, stock)
WHERE NOT EXISTS (
    SELECT 1
    FROM products AS existing
    WHERE existing.name = seed.name
);
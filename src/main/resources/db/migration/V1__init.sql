-- Flyway V1: init schema
CREATE TABLE IF NOT EXISTS restaurant (
    id BIGSERIAL PRIMARY KEY,
    city VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    estimated_cost INT NOT NULL,
    average_rating NUMERIC(3,1) NOT NULL,
    votes INT NOT NULL
);

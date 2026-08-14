CREATE TABLE IF NOT EXISTS suppliers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    tax_id VARCHAR(50) NOT NULL UNIQUE,
    country VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    contact_email VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS booking_requests (
    id BIGSERIAL PRIMARY KEY,
    booking_code VARCHAR(100) NOT NULL UNIQUE,
    issue_date DATE NOT NULL,
    expiration_date DATE NOT NULL,
    currency VARCHAR(10) NOT NULL,
    incoterm_code VARCHAR(10) NOT NULL CHECK (incoterm_code IN ('FOB','CIF','EXW','DDP','CFR')),
    freight_mode VARCHAR(10) NOT NULL CHECK (freight_mode IN ('AIR','SEA','ROAD')),
    origin_country VARCHAR(100) NOT NULL,
    destination_country VARCHAR(100) NOT NULL,
    fob_value NUMERIC(19,2) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT','CONFIRMED','CANCELLED')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    supplier_id BIGINT NOT NULL REFERENCES suppliers(id)
);

CREATE TABLE IF NOT EXISTS booking_items (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(19,2) NOT NULL CHECK (unit_price > 0),
    total_amount NUMERIC(19,2) NOT NULL,
    booking_request_id BIGINT NOT NULL REFERENCES booking_requests(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_booking_code ON booking_requests(booking_code);
CREATE INDEX IF NOT EXISTS idx_booking_issue_date ON booking_requests(issue_date);
CREATE INDEX IF NOT EXISTS idx_booking_status ON booking_requests(status);
CREATE INDEX IF NOT EXISTS idx_booking_freight_mode ON booking_requests(freight_mode);
CREATE INDEX IF NOT EXISTS idx_supplier_tax_id ON suppliers(tax_id);

INSERT INTO suppliers (name, tax_id, country, address, contact_email)
VALUES
('Nuevo Proveedor SpA', '76.123.456-7', 'Chile', 'Av. Nueva 1234, Santiago', 'contacto@nuevoproveedor.cl'),
('Antiguo  Proveedor SpA', '99.888.777-6', 'Chile', 'Av. antigua  1234, Santiago', 'contacto@antiguoproveedor.cl')
('Importadora java spring SpA ', '77.555.444-3', 'Chile', 'Av. Springoot, Santiago', 'contacto@pruebatecnica.cl')
ON CONFLICT (tax_id) DO NOTHING;

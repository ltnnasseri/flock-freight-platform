-- ============================================================
-- Flock Freight Platform - Initial Schema
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- -------------------------------------------------------
-- Shippers: companies that submit shipment requests
-- -------------------------------------------------------
CREATE TABLE shippers (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(50),
    company_code    VARCHAR(50) NOT NULL UNIQUE,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------
-- Carriers: trucking companies that haul freight
-- -------------------------------------------------------
CREATE TABLE carriers (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    mc_number       VARCHAR(50) NOT NULL UNIQUE,
    dot_number      VARCHAR(50),
    max_capacity_lbs DECIMAL(10,2) NOT NULL DEFAULT 44000,
    available       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------
-- Shipments: individual freight requests from shippers
-- -------------------------------------------------------
CREATE TABLE shipments (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    shipper_id          UUID NOT NULL REFERENCES shippers(id),
    reference_number    VARCHAR(100) NOT NULL UNIQUE,
    status              VARCHAR(50) NOT NULL DEFAULT 'PENDING',

    -- Origin
    origin_address      VARCHAR(500) NOT NULL,
    origin_city         VARCHAR(100) NOT NULL,
    origin_state        VARCHAR(50) NOT NULL,
    origin_zip          VARCHAR(20) NOT NULL,
    origin_lat          DECIMAL(9,6),
    origin_lon          DECIMAL(9,6),

    -- Destination
    dest_address        VARCHAR(500) NOT NULL,
    dest_city           VARCHAR(100) NOT NULL,
    dest_state          VARCHAR(50) NOT NULL,
    dest_zip            VARCHAR(20) NOT NULL,
    dest_lat            DECIMAL(9,6),
    dest_lon            DECIMAL(9,6),

    -- Freight details
    weight_lbs          DECIMAL(10,2) NOT NULL,
    linear_feet         DECIMAL(6,2),
    pallet_count        INTEGER,
    commodity_type      VARCHAR(100),
    hazmat              BOOLEAN NOT NULL DEFAULT FALSE,
    temperature_controlled BOOLEAN NOT NULL DEFAULT FALSE,

    -- Schedule
    pickup_window_start TIMESTAMPTZ NOT NULL,
    pickup_window_end   TIMESTAMPTZ NOT NULL,
    delivery_window_start TIMESTAMPTZ NOT NULL,
    delivery_window_end TIMESTAMPTZ NOT NULL,

    -- Pricing
    quoted_rate_cents   BIGINT,
    final_rate_cents    BIGINT,

    created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_shipment_status CHECK (status IN (
        'PENDING', 'POOLING', 'POOLED', 'ASSIGNED', 'PICKED_UP', 'IN_TRANSIT', 'DELIVERED', 'CANCELLED'
    )),
    CONSTRAINT chk_weight_positive CHECK (weight_lbs > 0),
    CONSTRAINT chk_pickup_window CHECK (pickup_window_end > pickup_window_start),
    CONSTRAINT chk_delivery_window CHECK (delivery_window_end > delivery_window_start)
);

-- -------------------------------------------------------
-- Shipment Pools: 2-3 shipments combined into one truck
-- -------------------------------------------------------
CREATE TABLE shipment_pools (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pool_code       VARCHAR(100) NOT NULL UNIQUE,
    status          VARCHAR(50) NOT NULL DEFAULT 'FORMING',
    carrier_id      UUID REFERENCES carriers(id),
    total_weight_lbs DECIMAL(10,2),
    efficiency_score DECIMAL(5,4),  -- 0.0 to 1.0
    route_distance_miles DECIMAL(10,2),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_pool_status CHECK (status IN (
        'FORMING', 'CONFIRMED', 'ASSIGNED', 'IN_TRANSIT', 'COMPLETED', 'DISSOLVED'
    ))
);

-- -------------------------------------------------------
-- Pool-Shipment join table (a pool contains 2-3 shipments)
-- -------------------------------------------------------
CREATE TABLE pool_shipments (
    pool_id         UUID NOT NULL REFERENCES shipment_pools(id),
    shipment_id     UUID NOT NULL REFERENCES shipments(id) UNIQUE,
    position        INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (pool_id, shipment_id)
);

-- -------------------------------------------------------
-- Shipment status history for audit trail
-- -------------------------------------------------------
CREATE TABLE shipment_status_history (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    shipment_id     UUID NOT NULL REFERENCES shipments(id),
    previous_status VARCHAR(50),
    new_status      VARCHAR(50) NOT NULL,
    changed_by      VARCHAR(255),
    notes           TEXT,
    changed_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------
-- Indexes for performance
-- -------------------------------------------------------
CREATE INDEX idx_shipments_shipper ON shipments(shipper_id);
CREATE INDEX idx_shipments_status ON shipments(status);
CREATE INDEX idx_shipments_pickup_window ON shipments(pickup_window_start, pickup_window_end);
CREATE INDEX idx_shipments_origin_zip ON shipments(origin_zip);
CREATE INDEX idx_shipments_dest_zip ON shipments(dest_zip);
CREATE INDEX idx_pool_shipments_pool ON pool_shipments(pool_id);
CREATE INDEX idx_status_history_shipment ON shipment_status_history(shipment_id);
CREATE INDEX idx_pools_status ON shipment_pools(status);

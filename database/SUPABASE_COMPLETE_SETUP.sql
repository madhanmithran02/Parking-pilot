-- ============================================
-- RideZone Parking System - Supabase Setup
-- Copy and paste this ENTIRE script into Supabase SQL Editor
-- ============================================

-- Clean up existing tables (if any)
DROP TABLE IF EXISTS feedback CASCADE;
DROP TABLE IF EXISTS reservations CASCADE;
DROP TABLE IF EXISTS parking_slots CASCADE;
DROP TABLE IF EXISTS parking_areas CASCADE;

-- ============================================
-- Create Tables
-- ============================================

-- 1. Parking Areas Table
CREATE TABLE parking_areas (
    id BIGSERIAL PRIMARY KEY,
    area_code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    capacity INTEGER NOT NULL,
    type VARCHAR(50) NOT NULL,
    available_slots INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT check_capacity CHECK (capacity > 0),
    CONSTRAINT check_available_slots CHECK (available_slots >= 0 AND available_slots <= capacity)
);

COMMENT ON TABLE parking_areas IS 'Stores parking zone information (Car, Bike, Mixed)';

-- 2. Parking Slots Table
CREATE TABLE parking_slots (
    id BIGSERIAL PRIMARY KEY,
    area_code VARCHAR(10) NOT NULL,
    slot_number INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'available',
    current_reservation_id BIGINT,
    CONSTRAINT unique_area_slot UNIQUE (area_code, slot_number),
    CONSTRAINT check_status CHECK (status IN ('available', 'reserved', 'occupied'))
);

COMMENT ON TABLE parking_slots IS 'Individual parking spots in each zone';

-- 3. Reservations Table
CREATE TABLE reservations (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    area_code VARCHAR(10) NOT NULL,
    slot_number INTEGER NOT NULL,
    vehicle_reg VARCHAR(50) NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    start_at TIMESTAMP NOT NULL,
    end_at TIMESTAMP NOT NULL,
    qr_id VARCHAR(255) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'reserved',
    entered_at TIMESTAMP,
    exited_at TIMESTAMP,
    fine_amount DOUBLE PRECISION DEFAULT 0.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_reservation_status CHECK (status IN ('reserved', 'active', 'completed', 'cancelled')),
    CONSTRAINT check_vehicle_type CHECK (vehicle_type IN ('car', 'bike', 'suv', 'scooter')),
    CONSTRAINT check_time_range CHECK (end_at > start_at),
    CONSTRAINT check_fine_amount CHECK (fine_amount >= 0)
);

COMMENT ON TABLE reservations IS 'Parking reservations with QR codes and timestamps';

-- 4. Feedback Table
CREATE TABLE feedback (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    rating INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_rating CHECK (rating >= 1 AND rating <= 5)
);

COMMENT ON TABLE feedback IS 'User ratings and feedback';

-- ============================================
-- Create Indexes for Better Performance
-- ============================================

CREATE INDEX idx_parking_slots_area_code ON parking_slots(area_code);
CREATE INDEX idx_parking_slots_status ON parking_slots(status);
CREATE INDEX idx_parking_slots_area_status ON parking_slots(area_code, status);

CREATE INDEX idx_reservations_user_id ON reservations(user_id);
CREATE INDEX idx_reservations_qr_id ON reservations(qr_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reservations_created_at ON reservations(created_at DESC);
CREATE INDEX idx_reservations_area_slot ON reservations(area_code, slot_number);

CREATE INDEX idx_feedback_created_at ON feedback(created_at DESC);
CREATE INDEX idx_feedback_user_id ON feedback(user_id);

-- ============================================
-- Insert Initial Data - Parking Areas
-- ============================================

INSERT INTO parking_areas (area_code, name, capacity, type, available_slots, active)
VALUES 
    ('A', '🚗 Car Zone Alpha', 80, 'car', 80, true),
    ('B', '🏍️ Bike Zone Beta', 70, 'bike', 70, true),
    ('C', '🚙 Mixed Zone Gamma', 50, 'mixed', 50, true);

-- ============================================
-- Insert Initial Data - Parking Slots
-- ============================================

-- Car Zone Alpha - 80 slots
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'A', generate_series, 'available'
FROM generate_series(1, 80);

-- Bike Zone Beta - 70 slots
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'B', generate_series, 'available'
FROM generate_series(1, 70);

-- Mixed Zone Gamma - 50 slots
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'C', generate_series, 'available'
FROM generate_series(1, 50);

-- ============================================
-- Verification Queries
-- ============================================

-- Check tables created
SELECT 
    schemaname,
    tablename
FROM pg_catalog.pg_tables 
WHERE schemaname = 'public'
ORDER BY tablename;

-- Check parking areas
SELECT 
    area_code,
    name,
    capacity,
    available_slots,
    type
FROM parking_areas
ORDER BY area_code;

-- Check slot distribution
SELECT 
    area_code,
    COUNT(*) as total_slots,
    status
FROM parking_slots
GROUP BY area_code, status
ORDER BY area_code;

-- Success message
SELECT 
    '✅ Database setup complete!' as status,
    'Total Areas: ' || (SELECT COUNT(*) FROM parking_areas) as areas,
    'Total Slots: ' || (SELECT COUNT(*) FROM parking_slots) as slots;

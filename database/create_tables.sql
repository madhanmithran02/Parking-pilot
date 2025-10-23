-- RideZone Parking System - Database Schema
-- Run this script in your Supabase SQL Editor if tables are not created automatically

-- Drop existing tables if they exist (optional - uncomment if needed)
-- DROP TABLE IF EXISTS feedback CASCADE;
-- DROP TABLE IF EXISTS reservations CASCADE;
-- DROP TABLE IF EXISTS parking_slots CASCADE;
-- DROP TABLE IF EXISTS parking_areas CASCADE;

-- Table: parking_areas
CREATE TABLE IF NOT EXISTS parking_areas (
    id BIGSERIAL PRIMARY KEY,
    area_code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    capacity INTEGER NOT NULL,
    type VARCHAR(50) NOT NULL,
    available_slots INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT check_capacity CHECK (capacity > 0),
    CONSTRAINT check_available_slots CHECK (available_slots >= 0)
);

-- Table: parking_slots
CREATE TABLE IF NOT EXISTS parking_slots (
    id BIGSERIAL PRIMARY KEY,
    area_code VARCHAR(10) NOT NULL,
    slot_number INTEGER NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'available',
    current_reservation_id BIGINT,
    CONSTRAINT unique_area_slot UNIQUE (area_code, slot_number),
    CONSTRAINT check_status CHECK (status IN ('available', 'reserved', 'occupied'))
);

-- Table: reservations
CREATE TABLE IF NOT EXISTS reservations (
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
    CONSTRAINT check_time_range CHECK (end_at > start_at)
);

-- Table: feedback
CREATE TABLE IF NOT EXISTS feedback (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    rating INTEGER NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT check_rating CHECK (rating >= 1 AND rating <= 5)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_parking_slots_area_code ON parking_slots(area_code);
CREATE INDEX IF NOT EXISTS idx_parking_slots_status ON parking_slots(status);
CREATE INDEX IF NOT EXISTS idx_reservations_user_id ON reservations(user_id);
CREATE INDEX IF NOT EXISTS idx_reservations_qr_id ON reservations(qr_id);
CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations(status);
CREATE INDEX IF NOT EXISTS idx_reservations_created_at ON reservations(created_at);
CREATE INDEX IF NOT EXISTS idx_feedback_created_at ON feedback(created_at);

-- Insert initial parking areas
INSERT INTO parking_areas (area_code, name, capacity, type, available_slots, active)
VALUES 
    ('A', '🚗 Car Zone Alpha', 80, 'car', 80, true),
    ('B', '🏍️ Bike Zone Beta', 70, 'bike', 70, true),
    ('C', '🚙 Mixed Zone Gamma', 50, 'mixed', 50, true)
ON CONFLICT (area_code) DO NOTHING;

-- Insert parking slots for Car Zone Alpha (80 slots)
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'A', generate_series, 'available'
FROM generate_series(1, 80)
ON CONFLICT (area_code, slot_number) DO NOTHING;

-- Insert parking slots for Bike Zone Beta (70 slots)
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'B', generate_series, 'available'
FROM generate_series(1, 70)
ON CONFLICT (area_code, slot_number) DO NOTHING;

-- Insert parking slots for Mixed Zone Gamma (50 slots)
INSERT INTO parking_slots (area_code, slot_number, status)
SELECT 'C', generate_series, 'available'
FROM generate_series(1, 50)
ON CONFLICT (area_code, slot_number) DO NOTHING;

-- Verify the setup
SELECT 'Tables created successfully!' as message;
SELECT 'Total Parking Areas: ' || COUNT(*) as status FROM parking_areas;
SELECT 'Total Parking Slots: ' || COUNT(*) as status FROM parking_slots;

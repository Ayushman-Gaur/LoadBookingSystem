CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- CREATE TABLE users (
--                        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
--                        username VARCHAR(255) UNIQUE NOT NULL,
--                        password VARCHAR(255) NOT NULL,
--                        role VARCHAR(50) NOT NULL CHECK (role IN ('SHIPPER', 'TRANSPORTER')),
--                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
--                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- );

CREATE TABLE loads (
                       id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                       shipper_id VARCHAR(255) NOT NULL,
                       loading_point VARCHAR(255) NOT NULL,
                       unloading_point VARCHAR(255) NOT NULL,
                       loading_date TIMESTAMP NOT NULL,
                       unloading_date TIMESTAMP NOT NULL,
                       product_type VARCHAR(255) NOT NULL,
                       truck_type VARCHAR(255) NOT NULL,
                       no_of_trucks INTEGER NOT NULL CHECK (no_of_trucks > 0),
                       weight DOUBLE PRECISION NOT NULL CHECK (weight > 0),
                       comment TEXT,
                       date_posted TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       status VARCHAR(20) NOT NULL DEFAULT 'POSTED',
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

--                        CONSTRAINT fk_loads_shipper FOREIGN KEY (shipper_id) REFERENCES users(id) ON DELETE CASCADE,
                       CONSTRAINT loads_status_check CHECK (status IN ('POSTED', 'BOOKED', 'CANCELLED'))
);

CREATE TABLE bookings (
                          id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                          load_id UUID NOT NULL,
                          transporter_id VARCHAR(255) NOT NULL,
                          proposed_rate DOUBLE PRECISION NOT NULL CHECK (proposed_rate > 0),
                          comment TEXT,
                          status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                          requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT bookings_status_check CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
--                           CONSTRAINT fk_bookings_transporter FOREIGN KEY (transporter_id) REFERENCES users(id) ON DELETE CASCADE,
                          CONSTRAINT fk_bookings_load FOREIGN KEY (load_id) REFERENCES loads(id) ON DELETE CASCADE
);

-- Indexes for performance
CREATE INDEX idx_loads_shipper_id ON loads(shipper_id);
CREATE INDEX idx_loads_status ON loads(status);
CREATE INDEX idx_loads_truck_type ON loads(truck_type);
CREATE INDEX idx_loads_date_posted ON loads(date_posted);

CREATE INDEX idx_bookings_load_id ON bookings(load_id);
CREATE INDEX idx_bookings_transporter_id ON bookings(transporter_id);
CREATE INDEX idx_bookings_status ON bookings(status);

-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_loads_updated_at BEFORE UPDATE ON loads FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_bookings_updated_at BEFORE UPDATE ON bookings FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
-- CREATE TRIGGER update_users_updated_at
--     BEFORE UPDATE ON users
--     FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
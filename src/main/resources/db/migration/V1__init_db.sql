CREATE TABLE taxi (
    taxi_id BIGSERIAL PRIMARY KEY,
    taxi_type VARCHAR(50),
    taxi_name VARCHAR(255),
    taxi_license_plate VARCHAR(20),
    taxi_experience REAL
);

CREATE TABLE call_taxi (
    id BIGSERIAL PRIMARY KEY,
    taxi_id BIGINT NOT NULL,
    price NUMERIC(19, 2),
    time INT,
    trip_time INT,
    user_email VARCHAR(255),
    CONSTRAINT fk_call_taxi_taxi FOREIGN KEY (taxi_id) REFERENCES taxi (taxi_id)
);

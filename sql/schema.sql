-- College Bus Delay & Route Analytics Platform
-- MySQL 8.0+ Schema

CREATE DATABASE IF NOT EXISTS college_bus_analytics
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE college_bus_analytics;

DROP TABLE IF EXISTS student_feedback;
DROP TABLE IF EXISTS delay_observations;
DROP TABLE IF EXISTS buses;
DROP TABLE IF EXISTS routes;

CREATE TABLE routes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    route_code VARCHAR(20) NOT NULL UNIQUE,
    route_name VARCHAR(120) NOT NULL,
    origin VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL DEFAULT 'Main College Campus',
    scheduled_arrival_time TIME NOT NULL,
    distance_km DECIMAL(6,2) NOT NULL DEFAULT 0.00,
    stops_summary VARCHAR(255) NOT NULL DEFAULT '',
    delay_threshold_minutes INT NOT NULL DEFAULT 5,
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE buses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bus_number VARCHAR(20) NOT NULL UNIQUE,
    registration_no VARCHAR(30) NOT NULL UNIQUE,
    capacity INT NOT NULL DEFAULT 50,
    driver_name VARCHAR(100) NOT NULL,
    driver_phone VARCHAR(20) NOT NULL DEFAULT '',
    route_id INT NULL,
    status ENUM('ACTIVE', 'MAINTENANCE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bus_route
        FOREIGN KEY (route_id) REFERENCES routes(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE delay_observations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    observation_date DATE NOT NULL,
    route_id INT NOT NULL,
    bus_id INT NOT NULL,
    scheduled_time TIME NOT NULL,
    actual_time TIME NOT NULL,
    delay_minutes INT NOT NULL,
    delay_status ENUM('EARLY', 'ON_TIME', 'MINOR_DELAY', 'SEVERE_DELAY') NOT NULL,
    traffic_level ENUM('LOW', 'MODERATE', 'HIGH', 'SEVERE') NOT NULL DEFAULT 'MODERATE',
    weather_condition VARCHAR(50) NOT NULL DEFAULT 'Clear',
    delay_reason VARCHAR(100) NOT NULL DEFAULT 'None',
    remarks VARCHAR(255) NOT NULL DEFAULT '',
    recorded_by VARCHAR(80) NOT NULL DEFAULT 'Transport Coordinator',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_obs_route
        FOREIGN KEY (route_id) REFERENCES routes(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_obs_bus
        FOREIGN KEY (bus_id) REFERENCES buses(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    UNIQUE KEY uq_obs_date_bus_sched (observation_date, bus_id, scheduled_time),
    INDEX idx_obs_date (observation_date),
    INDEX idx_obs_route_date (route_id, observation_date)
) ENGINE=InnoDB;

CREATE TABLE student_feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    student_roll_no VARCHAR(40) NOT NULL,
    route_id INT NOT NULL,
    bus_id INT NULL,
    travel_date DATE NOT NULL,
    rating TINYINT NOT NULL,
    issue_category VARCHAR(80) NOT NULL,
    comments TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_feedback_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_feedback_route
        FOREIGN KEY (route_id) REFERENCES routes(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_feedback_bus
        FOREIGN KEY (bus_id) REFERENCES buses(id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    INDEX idx_feedback_route (route_id),
    INDEX idx_feedback_date (travel_date)
) ENGINE=InnoDB;

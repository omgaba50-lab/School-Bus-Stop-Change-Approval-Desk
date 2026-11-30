

-- The Java application automatically creates all five tables and inserts
-- two sample routes, their stops, and two sample buses on first run.


-- 1. Create Database
CREATE DATABASE IF NOT EXISTS school_bus_db;

USE school_bus_db;
I
-- 2. Routes Table
CREATE TABLE IF NOT EXISTS routes (
    route_id INT PRIMARY KEY,
    route_name VARCHAR(60) NOT NULL
);

-- 3. Stops Table
CREATE TABLE IF NOT EXISTS stops (
    stop_id INT AUTO_INCREMENT PRIMARY KEY,
    route_id INT NOT NULL,
    stop_name VARCHAR(80) NOT NULL,
    UNIQUE(route_id, stop_name),
    FOREIGN KEY (route_id) REFERENCES routes(route_id)
);

-- 4. Buses Table
CREATE TABLE IF NOT EXISTS buses (
    bus_id INT PRIMARY KEY,
    bus_number VARCHAR(30) NOT NULL,
    route_id INT NOT NULL,
    capacity INT NOT NULL,
    FOREIGN KEY (route_id) REFERENCES routes(route_id)
);

-- 5. Students Table
CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    class_name VARCHAR(20),
    bus_id INT NOT NULL,
    pickup_stop VARCHAR(80) NOT NULL,
    parent_name VARCHAR(80),
    parent_contact VARCHAR(20),
    FOREIGN KEY (bus_id) REFERENCES buses(bus_id)
);

-- 6. Stop Change Requests Table
CREATE TABLE IF NOT EXISTS stop_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    old_stop VARCHAR(80),
    new_stop VARCHAR(80),
    request_type VARCHAR(20),
    effective_date DATE,
    end_date DATE,
    status VARCHAR(20) DEFAULT 'SUBMITTED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

-- 7. Insert Sample Routes
INSERT IGNORE INTO routes VALUES
(1, 'Route A'),
(2, 'Route B');

-- 8. Insert Sample Stops
INSERT IGNORE INTO stops (route_id, stop_name) VALUES
(1, 'Sector 15'),
(1, 'Sector 22'),
(1, 'Sector 17'),
(1, 'City Centre'),
(2, 'Sector 34'),
(2, 'Railway Station');

-- 9. Insert Sample Buses
INSERT IGNORE INTO buses VALUES
(201, 'BUS-201', 1, 40),
(202, 'BUS-202', 2, 35);

-- 10. Check Database
SELECT * FROM routes;
SELECT * FROM stops;
SELECT * FROM buses;
SELECT * FROM students;
SELECT * FROM stop_requests;

-- Seed Data: 5 Routes, 6 Buses, 7 Days of Transport Observations (35 records >= 5-day requirement), and Student Feedback
USE college_bus_analytics;

DELETE FROM student_feedback;
DELETE FROM delay_observations;
DELETE FROM buses;
DELETE FROM routes;

INSERT INTO routes (id, route_code, route_name, origin, destination, scheduled_arrival_time, distance_km, stops_summary, delay_threshold_minutes, status) VALUES
(1, 'R-101', 'North City Express', 'North City Terminal', 'Main College Campus', '08:30:00', 22.50, 'North Terminal -> Ring Road -> Flyover Junction -> City Hospital -> Campus Gate 1', 5, 'ACTIVE'),
(2, 'R-102', 'Metro Hub Shuttle', 'Central Metro Station', 'Main College Campus', '08:35:00', 16.80, 'Central Metro -> Railway Gate -> Civic Center -> Science Square -> Campus Gate 1', 5, 'ACTIVE'),
(3, 'R-103', 'East Suburb Link', 'Eastwood Residency', 'Main College Campus', '08:40:00', 14.20, 'Eastwood -> Lakeview -> Stadium Circle -> Green Park -> Campus Gate 2', 5, 'ACTIVE'),
(4, 'R-104', 'Tech Park Corridor', 'IT Corridor Phase 2', 'Main College Campus', '08:25:00', 18.00, 'IT Phase 2 -> Outer Expressway -> Innovation Hub -> Campus Gate 1', 5, 'ACTIVE'),
(5, 'R-105', 'South Bypass Express', 'South Market Depot', 'Main College Campus', '08:45:00', 20.40, 'South Depot -> Old Market -> River Bridge -> Bypass Toll -> Campus Gate 2', 5, 'ACTIVE');

INSERT INTO buses (id, bus_number, registration_no, capacity, driver_name, driver_phone, route_id, status) VALUES
(1, 'CB-01', 'KA-01-F-4101', 54, 'Ramesh Kumar', '9845011101', 1, 'ACTIVE'),
(2, 'CB-02', 'KA-01-F-4102', 54, 'Suresh Nair', '9845011102', 2, 'ACTIVE'),
(3, 'CB-03', 'KA-01-F-4103', 48, 'Vikram Singh', '9845011103', 3, 'ACTIVE'),
(4, 'CB-04', 'KA-01-F-4104', 54, 'Mahesh Patel', '9845011104', 4, 'ACTIVE'),
(5, 'CB-05', 'KA-01-F-4105', 50, 'Anil Sharma', '9845011105', 5, 'ACTIVE'),
(6, 'CB-06', 'KA-01-F-4106', 45, 'Deepak Verma', '9845011106', 1, 'MAINTENANCE');

-- 7 consecutive days of observations (2026-12-10 through 2026-12-16) comparing scheduled vs actual arrival times
INSERT INTO delay_observations (observation_date, route_id, bus_id, scheduled_time, actual_time, delay_minutes, delay_status, traffic_level, weather_condition, delay_reason, remarks, recorded_by) VALUES
-- Day 1: 2026-12-10
('2026-12-10', 1, 1, '08:30:00', '08:48:00', 18, 'SEVERE_DELAY', 'SEVERE', 'Clear', 'Highway Construction', 'Single-lane bottleneck near Flyover Junction.', 'Gate Security'),
('2026-12-10', 2, 2, '08:35:00', '08:47:00', 12, 'MINOR_DELAY', 'HIGH', 'Clear', 'Railway Crossing', 'Level crossing closed for 9 minutes.', 'Gate Security'),
('2026-12-10', 3, 3, '08:40:00', '08:42:00', 2, 'ON_TIME', 'MODERATE', 'Clear', 'None', 'Smooth arrival within tolerance.', 'Gate Security'),
('2026-12-10', 4, 4, '08:25:00', '08:23:00', -2, 'EARLY', 'LOW', 'Clear', 'None', 'Expressway traffic light.', 'Gate Security'),
('2026-12-10', 5, 5, '08:45:00', '08:59:00', 14, 'MINOR_DELAY', 'HIGH', 'Clear', 'Market Bottleneck', 'Delivery trucks blocking Old Market lane.', 'Gate Security'),

-- Day 2: 2026-12-11
('2026-12-11', 1, 1, '08:30:00', '08:52:00', 22, 'SEVERE_DELAY', 'SEVERE', 'Light Rain', 'Highway Construction', 'Rain slowed merging traffic at Ring Road.', 'Gate Security'),
('2026-12-11', 2, 2, '08:35:00', '08:49:00', 14, 'MINOR_DELAY', 'HIGH', 'Light Rain', 'Overcrowding Boarding', 'Extra boarding time at Central Metro.', 'Gate Security'),
('2026-12-11', 3, 3, '08:40:00', '08:49:00', 9, 'MINOR_DELAY', 'HIGH', 'Light Rain', 'Signal Congestion', 'Wet roads delayed Stadium Circle signal.', 'Gate Security'),
('2026-12-11', 4, 4, '08:25:00', '08:26:00', 1, 'ON_TIME', 'MODERATE', 'Light Rain', 'None', 'Arrived 1 minute after schedule.', 'Gate Security'),
('2026-12-11', 5, 5, '08:45:00', '09:03:00', 18, 'SEVERE_DELAY', 'SEVERE', 'Light Rain', 'Late Depot Dispatch', 'Departed 8 min late + Market Bottleneck.', 'Gate Security'),

-- Day 3: 2026-12-12
('2026-12-12', 1, 1, '08:30:00', '08:44:00', 14, 'MINOR_DELAY', 'HIGH', 'Clear', 'Signal Congestion', 'Heavy morning rush at City Hospital signal.', 'Transport Coordinator'),
('2026-12-12', 2, 2, '08:35:00', '08:45:00', 10, 'MINOR_DELAY', 'HIGH', 'Clear', 'Railway Crossing', 'Freight train delayed Railway Gate crossing.', 'Transport Coordinator'),
('2026-12-12', 3, 3, '08:40:00', '08:40:00', 0, 'ON_TIME', 'LOW', 'Clear', 'None', 'Exact on-time arrival.', 'Transport Coordinator'),
('2026-12-12', 4, 4, '08:25:00', '08:24:00', -1, 'EARLY', 'LOW', 'Clear', 'None', 'Normal expressway run.', 'Transport Coordinator'),
('2026-12-12', 5, 5, '08:45:00', '08:55:00', 10, 'MINOR_DELAY', 'HIGH', 'Clear', 'Market Bottleneck', 'Slow movement past Old Market.', 'Transport Coordinator'),

-- Day 4: 2026-12-13
('2026-12-13', 1, 1, '08:30:00', '08:41:00', 11, 'MINOR_DELAY', 'HIGH', 'Foggy', 'Highway Construction', 'Reduced visibility near Ring Road.', 'Transport Coordinator'),
('2026-12-13', 2, 2, '08:35:00', '08:42:00', 7, 'MINOR_DELAY', 'MODERATE', 'Foggy', 'Overcrowding Boarding', 'Queue at Metro pickup bay.', 'Transport Coordinator'),
('2026-12-13', 3, 3, '08:40:00', '08:39:00', -1, 'EARLY', 'LOW', 'Foggy', 'None', 'Weekend light traffic.', 'Transport Coordinator'),
('2026-12-13', 4, 4, '08:25:00', '08:25:00', 0, 'ON_TIME', 'LOW', 'Foggy', 'None', 'Punctual arrival.', 'Transport Coordinator'),
('2026-12-13', 5, 5, '08:45:00', '08:53:00', 8, 'MINOR_DELAY', 'MODERATE', 'Foggy', 'Late Depot Dispatch', 'Delayed fueling at South Depot.', 'Transport Coordinator'),

-- Day 5: 2026-12-14
('2026-12-14', 1, 1, '08:30:00', '08:55:00', 25, 'SEVERE_DELAY', 'SEVERE', 'Heavy Rain', 'Highway Construction', 'Waterlogging + construction at Flyover Junction.', 'Gate Security'),
('2026-12-14', 2, 2, '08:35:00', '08:51:00', 16, 'SEVERE_DELAY', 'SEVERE', 'Heavy Rain', 'Railway Crossing', 'Double train crossing + rain slowdown.', 'Gate Security'),
('2026-12-14', 3, 3, '08:40:00', '08:48:00', 8, 'MINOR_DELAY', 'HIGH', 'Heavy Rain', 'Weather Slowdown', 'Slow driving due to poor drainage near Lakeview.', 'Gate Security'),
('2026-12-14', 4, 4, '08:25:00', '08:31:00', 6, 'MINOR_DELAY', 'MODERATE', 'Heavy Rain', 'Weather Slowdown', 'Rain reduced expressway speed.', 'Gate Security'),
('2026-12-14', 5, 5, '08:45:00', '09:04:00', 19, 'SEVERE_DELAY', 'SEVERE', 'Heavy Rain', 'Market Bottleneck', 'Flooded underpass near Bypass Toll.', 'Gate Security'),

-- Day 6: 2026-12-15
('2026-12-15', 1, 1, '08:30:00', '08:46:00', 16, 'SEVERE_DELAY', 'SEVERE', 'Clear', 'Highway Construction', 'Barricades narrowed lanes near City Hospital.', 'Gate Security'),
('2026-12-15', 2, 2, '08:35:00', '08:46:00', 11, 'MINOR_DELAY', 'HIGH', 'Clear', 'Overcrowding Boarding', 'Standing passengers delayed door closing.', 'Gate Security'),
('2026-12-15', 3, 3, '08:40:00', '08:43:00', 3, 'ON_TIME', 'MODERATE', 'Clear', 'None', 'Within 5-min schedule tolerance.', 'Gate Security'),
('2026-12-15', 4, 4, '08:25:00', '08:25:00', 0, 'ON_TIME', 'LOW', 'Clear', 'None', 'Right on schedule.', 'Gate Security'),
('2026-12-15', 5, 5, '08:45:00', '08:57:00', 12, 'MINOR_DELAY', 'HIGH', 'Clear', 'Market Bottleneck', 'Morning vegetable market congestion.', 'Gate Security'),

-- Day 7: 2026-12-16
('2026-12-16', 1, 1, '08:30:00', '08:45:00', 15, 'MINOR_DELAY', 'HIGH', 'Clear', 'Signal Congestion', 'Traffic police manual diversion at Ring Road.', 'Transport Coordinator'),
('2026-12-16', 2, 2, '08:35:00', '08:43:00', 8, 'MINOR_DELAY', 'HIGH', 'Clear', 'Railway Crossing', '6-minute wait at Railway Gate.', 'Transport Coordinator'),
('2026-12-16', 3, 3, '08:40:00', '08:41:00', 1, 'ON_TIME', 'MODERATE', 'Clear', 'None', 'Steady arrival.', 'Transport Coordinator'),
('2026-12-16', 4, 4, '08:25:00', '08:24:00', -1, 'EARLY', 'LOW', 'Clear', 'None', 'Consistently punctual route.', 'Transport Coordinator'),
('2026-12-16', 5, 5, '08:45:00', '08:58:00', 13, 'MINOR_DELAY', 'HIGH', 'Clear', 'Late Depot Dispatch', 'Departed 5 min late and hit Old Market traffic.', 'Transport Coordinator');

-- Student Feedback Entries
INSERT INTO student_feedback (student_name, student_roll_no, route_id, bus_id, travel_date, rating, issue_category, comments) VALUES
('Aarav Mehta', '23CS104', 1, 1, '2026-12-10', 2, 'Traffic Congestion', 'Flyover Junction construction adds 15-20 minutes every morning. Starting 15 minutes earlier would help us reach first-hour labs.'),
('Priya Nair', '23EC042', 1, 1, '2026-12-11', 1, 'Missed First Lecture', 'Reached campus at 8:52 AM when classes start at 8:45 AM. Please consider an alternate bypass route.'),
('Rohan Deshmukh', '24ME019', 1, 1, '2026-12-14', 2, 'Traffic Congestion', 'Waterlogging near Flyover Junction made the delay worse on Monday.'),
('Sneha Kulkarni', '23CS088', 2, 2, '2026-12-11', 2, 'Overcrowding', 'Bus CB-02 is completely packed after Civic Center stop; boarding takes too long.'),
('Karthik Rao', '22EE031', 2, 2, '2026-12-12', 3, 'Route Bottleneck', 'Railway Gate crossing delays the shuttle almost every morning between 8:10 and 8:20 AM.'),
('Divya Menon', '24BT012', 2, 2, '2026-12-15', 2, 'Overcrowding', 'Students have to stand in the aisle from Central Metro. Adding a second shuttle would solve both crowding and delays.'),
('Ananya Gupta', '23IT055', 3, 3, '2026-12-10', 5, 'Punctual Service', 'East Suburb Link is reliable and driver maintains safe speed.'),
('Siddharth Jain', '24CS027', 3, 3, '2026-12-14', 4, 'Weather Delay', 'Slight delay only on heavy rain days; otherwise reaches before 8:45 AM.'),
('Meera Krishnan', '23AI014', 4, 4, '2026-12-12', 5, 'Punctual Service', 'Always arrives on or before 8:25 AM. Best managed route.'),
('Varun Kapoor', '22CS110', 4, 4, '2026-12-15', 5, 'Punctual Service', 'Clean bus and consistent timing throughout the week.'),
('Neha Verma', '24EC063', 5, 5, '2026-12-11', 2, 'Late Departure', 'Bus frequently leaves South Market Depot 5-8 minutes late.'),
('Arjun Reddy', '23CE047', 5, 5, '2026-12-14', 1, 'Route Bottleneck', 'Old Market road is blocked by unloading trucks every morning; shifting stop to Main Ring Road could save 10 minutes.'),
('Pooja Joshi', '23CS071', 5, 5, '2026-12-16', 2, 'Late Departure', 'Missed morning attendance twice this week due to late arrival at Gate 2.'),
('Kabir Malhotra', '24CS099', 1, 1, '2026-12-16', 2, 'Traffic Congestion', 'Ring Road diversion caused another 15-minute delay today.'),
('Ishita Sen', '23EC015', 2, 2, '2026-12-16', 3, 'Route Bottleneck', 'Predictable 8-12 min delay at Railway Gate; adjusting departure by 10 min earlier would fix it.');

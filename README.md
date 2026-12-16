# College Bus Delay & Route Analytics Platform

A web-based platform built with **Java Server Pages (JSP)**, **Java Servlets**, and **MySQL** to record daily college bus arrival timings, compare actual vs. scheduled arrivals across 5+ days, analyze route-specific transport problems via student feedback, and generate weekly performance reports.

## Tech Stack
- **Frontend:** Java Server Pages (JSP), JSTL, HTML5, CSS3
- **Backend:** Java 17+, Jakarta Servlets (`HttpServlet`), MVC Service/DAO pattern
- **Database:** MySQL 8.0+ (`PreparedStatement` JDBC)
- **Build & Packaging:** Apache Maven (`war` packaging for Apache Tomcat 10.1+ / 11)

## Features Implemented
1. **Bus & Route Management (`/routes`, `/buses`)**
   - Create, edit, and delete college bus routes with scheduled arrival times, distance, stops, and on-time tolerance thresholds.
   - Register, edit, and assign buses and drivers to routes.
2. **Arrival & Delay Observation Logging (`/observations`)**
   - Record daily scheduled vs. actual arrival timings, traffic level, weather condition, delay reason, and field remarks.
   - Automatically calculates signed delay minutes (`actual - scheduled`) and classifies arrivals (`EARLY`, `ON_TIME`, `MINOR_DELAY`, `SEVERE_DELAY`).
3. **5+ Day Scheduled vs. Actual Timing Comparison (`/comparison`)**
   - Side-by-side multi-day arrival comparison matrix across all routes and observed dates.
   - Verifies the **5+ day observation requirement** and charts day-by-day average delays.
4. **Student Route Feedback (`/feedback`)**
   - Allows students to submit ratings (1–5), issue categories (`Traffic Congestion`, `Route Bottleneck`, `Overcrowding`, `Late Departure`, etc.), and detailed feedback.
   - Aggregates issue frequency to help diagnose route-specific transport problems.
5. **Route Delay Analytics & Dashboard (`/dashboard`)**
   - Calculates average delay, min/max delay, on-time %, and delay frequency per route.
   - Highlights **frequently delayed routes** (`CRITICAL` / `FREQUENTLY_DELAYED`) alongside root-cause summaries and actionable recommendations.
6. **Weekly Transport Performance Reports (`/reports`)**
   - Generates executive weekly summaries, route breakdowns, daily trends, printable reports, and one-click **CSV exports** (`?format=csv`).

## Database Setup (MySQL)
1. Start your MySQL server and run the schema and 7-day sample seed scripts:
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/seed_data.sql
   ```
   > `sql/seed_data.sql` seeds **5 routes**, **6 buses**, **7 consecutive days of arrival observations** (35 observations, exceeding the 5-day minimum), and **15 student feedback entries**.
2. Configure database credentials in `src/main/resources/db.properties` (or via environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`).

## Build & Deploy (Apache Tomcat 10.1+ / 11)
1. Build the WAR file with Maven:
   ```bash
   mvn clean package
   ```
2. Copy `target/bus-delay-analytics.war` into Tomcat's `webapps/` directory and start Tomcat.
3. Open `http://localhost:8080/bus-delay-analytics/` in your browser.

## Running Core Analytics Unit Tests (JDK 17+)
```bash
mkdir -p build/test-classes
javac -d build/test-classes \
  src/main/java/com/college/transport/model/*.java \
  src/main/java/com/college/transport/util/DelayCalculator.java \
  src/main/java/com/college/transport/util/DBConnection.java \
  src/main/java/com/college/transport/dao/*.java \
  src/main/java/com/college/transport/service/TransportAnalyticsService.java \
  src/test/java/com/college/transport/*.java
java -cp build/test-classes com.college.transport.DelayCalculatorTest
java -cp build/test-classes com.college.transport.TransportAnalyticsServiceTest
```

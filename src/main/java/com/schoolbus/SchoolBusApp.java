package com.schoolbus;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;

public class SchoolBusApp {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            createTables(con);
            addSampleData(con);
            System.out.println("Database connected successfully!");
            showMenu(con);
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            System.out.println("Check MySQL is running and DBConnection.java has the correct password.");
        }
    }

    private static void showMenu(Connection con) throws SQLException {
        while (true) {
            System.out.println("\n===== SCHOOL BUS STOP CHANGE DESK =====");
            System.out.println("1. Register student");
            System.out.println("2. View students");
            System.out.println("3. View buses and routes");
            System.out.println("4. Submit stop-change request");
            System.out.println("5. View all requests");
            System.out.println("6. Move request to Under Review");
            System.out.println("7. Approve request");
            System.out.println("8. Reject request");
            System.out.println("9. Route-wise passenger list");
            System.out.println("10. View pending requests");
            System.out.println("11. View approved requests");
            System.out.println("12. Exit");

            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1: registerStudent(con); break;
                    case 2: viewStudents(con); break;
                    case 3: viewBuses(con); break;
                    case 4: submitRequest(con); break;
                    case 5: viewRequests(con, "ALL"); break;
                    case 6: moveToReview(con); break;
                    case 7: approveRequest(con); break;
                    case 8: rejectRequest(con); break;
                    case 9: routeWisePassengers(con); break;
                    case 10: viewRequests(con, "PENDING"); break;
                    case 11: viewRequests(con, "APPROVED"); break;
                    case 12:
                        System.out.println("Thank you!");
                        return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (InvalidStopException | BusCapacityException e) {
                System.out.println("Validation error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void createTables(Connection con) throws SQLException {
        String[] queries = {
            "CREATE TABLE IF NOT EXISTS routes (route_id INT PRIMARY KEY, route_name VARCHAR(60) NOT NULL)",
            "CREATE TABLE IF NOT EXISTS stops (stop_id INT AUTO_INCREMENT PRIMARY KEY, route_id INT NOT NULL, stop_name VARCHAR(80) NOT NULL, UNIQUE(route_id, stop_name), FOREIGN KEY(route_id) REFERENCES routes(route_id))",
            "CREATE TABLE IF NOT EXISTS buses (bus_id INT PRIMARY KEY, bus_number VARCHAR(30) NOT NULL, route_id INT NOT NULL, capacity INT NOT NULL, FOREIGN KEY(route_id) REFERENCES routes(route_id))",
            "CREATE TABLE IF NOT EXISTS students (student_id INT PRIMARY KEY, name VARCHAR(80) NOT NULL, class_name VARCHAR(20), bus_id INT NOT NULL, pickup_stop VARCHAR(80) NOT NULL, parent_name VARCHAR(80), parent_contact VARCHAR(20), FOREIGN KEY(bus_id) REFERENCES buses(bus_id))",
            "CREATE TABLE IF NOT EXISTS stop_requests (request_id INT AUTO_INCREMENT PRIMARY KEY, student_id INT NOT NULL, old_stop VARCHAR(80) NOT NULL, new_stop VARCHAR(80) NOT NULL, request_type VARCHAR(20) NOT NULL, effective_date DATE NOT NULL, end_date DATE NULL, status VARCHAR(20) NOT NULL DEFAULT 'SUBMITTED', FOREIGN KEY(student_id) REFERENCES students(student_id))"
        };
        try (Statement st = con.createStatement()) {
            for (String query : queries) st.executeUpdate(query);
        }
    }

    private static void addSampleData(Connection con) throws SQLException {
        String[] queries = {
            "INSERT IGNORE INTO routes VALUES (1,'Route A'),(2,'Route B')",
            "INSERT IGNORE INTO stops(route_id,stop_name) VALUES (1,'Sector 15'),(1,'Sector 22'),(1,'Sector 17'),(1,'City Centre'),(2,'Sector 23'),(2,'Sector 34'),(2,'Railway Station')",
            "INSERT IGNORE INTO buses VALUES (201,'BUS-201',1,40),(202,'BUS-202',2,35)"
        };
        try (Statement st = con.createStatement()) {
            for (String query : queries) st.executeUpdate(query);
        }
    }

    private static void registerStudent(Connection con) throws SQLException, InvalidStopException, BusCapacityException {
        int id = readInt("Student ID: ");
        System.out.print("Student name: "); String name = sc.nextLine().trim();
        System.out.print("Class: "); String studentClass = sc.nextLine().trim();
        int busId = readInt("Bus ID (201 or 202): ");
        System.out.print("Pickup stop: "); String stop = sc.nextLine().trim();
        System.out.print("Parent name: "); String parent = sc.nextLine().trim();
        System.out.print("Parent contact: "); String contact = sc.nextLine().trim();

        validateStop(con, busId, stop);
        checkNewStudentCapacity(con, busId);
        String sql = "INSERT INTO students VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id); ps.setString(2, name); ps.setString(3, studentClass);
            ps.setInt(4, busId); ps.setString(5, stop); ps.setString(6, parent); ps.setString(7, contact);
            ps.executeUpdate();
            System.out.println("Student registered successfully.");
        }
    }

    private static void viewStudents(Connection con) throws SQLException {
        String sql = "SELECT s.*,b.bus_number FROM students s JOIN buses b ON s.bus_id=b.bus_id ORDER BY s.student_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- STUDENTS ---");
            while (rs.next()) {
                System.out.println(rs.getInt("student_id") + " | " + rs.getString("name")
                    + " | Class: " + rs.getString("class_name") + " | Bus: " + rs.getString("bus_number")
                    + " | Stop: " + rs.getString("pickup_stop") + " | Parent: " + rs.getString("parent_name")
                    + " | Contact: " + rs.getString("parent_contact"));
            }
        }
    }

    private static void viewBuses(Connection con) throws SQLException {
        String sql = "SELECT b.bus_id,b.bus_number,b.capacity,r.route_name,COUNT(s.student_id) total "
                   + "FROM buses b JOIN routes r ON b.route_id=r.route_id LEFT JOIN students s ON b.bus_id=s.bus_id "
                   + "GROUP BY b.bus_id,b.bus_number,b.capacity,r.route_name";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- BUSES ---");
            while (rs.next()) System.out.println("Bus " + rs.getInt("bus_id") + " | " + rs.getString("bus_number")
                + " | " + rs.getString("route_name") + " | Passengers: " + rs.getInt("total") + "/" + rs.getInt("capacity"));
        }
        System.out.println("Available stops:");
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(
                "SELECT r.route_name,s.stop_name FROM stops s JOIN routes r ON s.route_id=r.route_id ORDER BY r.route_id,s.stop_id")) {
            while (rs.next()) System.out.println(rs.getString(1) + " - " + rs.getString(2));
        }
    }

    private static void submitRequest(Connection con) throws SQLException, InvalidStopException, BusCapacityException {
        int studentId = readInt("Student ID: ");
        int busId;
        String oldStop;
        try (PreparedStatement ps = con.prepareStatement("SELECT bus_id,pickup_stop FROM students WHERE student_id=?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { System.out.println("Student not found."); return; }
                busId = rs.getInt("bus_id"); oldStop = rs.getString("pickup_stop");
            }
        }
        System.out.println("Current stop: " + oldStop);
        System.out.print("New stop: "); String newStop = sc.nextLine().trim();
        if (oldStop.equalsIgnoreCase(newStop)) { System.out.println("New stop is same as current stop."); return; }
        validateStop(con, busId, newStop);
        checkCapacity(con, busId);

        System.out.println("1. Temporary  2. Permanent");
        int typeChoice = readInt("Request type: ");
        if (typeChoice != 1 && typeChoice != 2) { System.out.println("Invalid type."); return; }
        String type = typeChoice == 1 ? "TEMPORARY" : "PERMANENT";
        LocalDate start = readDate("Effective date (YYYY-MM-DD): ");
        if (start.isBefore(LocalDate.now())) { System.out.println("Date cannot be in the past."); return; }
        LocalDate end = null;
        if (typeChoice == 1) {
            end = readDate("End date (YYYY-MM-DD): ");
            if (!end.isAfter(start)) { System.out.println("End date must be after effective date."); return; }
        }

        String sql = "INSERT INTO stop_requests(student_id,old_stop,new_stop,request_type,effective_date,end_date,status) VALUES(?,?,?,?,?,?, 'SUBMITTED')";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId); ps.setString(2, oldStop); ps.setString(3, newStop); ps.setString(4, type);
            ps.setDate(5, java.sql.Date.valueOf(start));
            if (end == null) ps.setNull(6, Types.DATE); else ps.setDate(6, java.sql.Date.valueOf(end));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) System.out.println("Request submitted. Request ID: " + keys.getInt(1));
            }
        }
    }

    private static void viewRequests(Connection con, String filter) throws SQLException {
        String sql = "SELECT * FROM stop_requests";
        if (filter.equals("PENDING")) sql += " WHERE status IN ('SUBMITTED','UNDER_REVIEW')";
        if (filter.equals("APPROVED")) sql += " WHERE status='APPROVED'";
        sql += " ORDER BY request_id";
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- " + filter + " REQUESTS ---");
            boolean found = false;
            while (rs.next()) { found = true; printRequest(rs); }
            if (!found) System.out.println("No requests found.");
        }
    }

    private static void moveToReview(Connection con) throws SQLException {
        int id = readInt("Request ID: ");
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE stop_requests SET status='UNDER_REVIEW' WHERE request_id=? AND status='SUBMITTED'")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() == 1 ? "Moved to UNDER_REVIEW." : "Request not found or already processed.");
        }
    }

    private static void approveRequest(Connection con) throws SQLException, InvalidStopException, BusCapacityException {
        int id = readInt("Request ID to approve: ");
        con.setAutoCommit(false);
        try {
            int studentId; int busId; String newStop; String status;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT student_id,new_stop,status FROM stop_requests WHERE request_id=? FOR UPDATE")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { System.out.println("Request not found."); con.rollback(); return; }
                    studentId = rs.getInt("student_id"); newStop = rs.getString("new_stop"); status = rs.getString("status");
                }
            }
            if (!status.equals("UNDER_REVIEW")) { System.out.println("Only UNDER_REVIEW requests can be approved."); con.rollback(); return; }
            try (PreparedStatement ps = con.prepareStatement("SELECT bus_id FROM students WHERE student_id=?")) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); busId = rs.getInt(1); }
            }
            validateStop(con, busId, newStop);
            checkCapacity(con, busId);
            try (PreparedStatement ps = con.prepareStatement("UPDATE students SET pickup_stop=? WHERE student_id=?")) {
                ps.setString(1, newStop); ps.setInt(2, studentId); ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("UPDATE stop_requests SET status='APPROVED' WHERE request_id=?")) {
                ps.setInt(1, id); ps.executeUpdate();
            }
            con.commit();
            System.out.println("Request approved. Student pickup stop updated.");
        } catch (SQLException | InvalidStopException | BusCapacityException e) {
            con.rollback(); throw e;
        } finally { con.setAutoCommit(true); }
    }

    private static void rejectRequest(Connection con) throws SQLException {
        int id = readInt("Request ID to reject: ");
        try (PreparedStatement ps = con.prepareStatement(
                "UPDATE stop_requests SET status='REJECTED' WHERE request_id=? AND status IN ('SUBMITTED','UNDER_REVIEW')")) {
            ps.setInt(1, id);
            System.out.println(ps.executeUpdate() == 1 ? "Request rejected." : "Request not found or already processed.");
        }
    }

    private static void routeWisePassengers(Connection con) throws SQLException {
        System.out.print("Route name (Route A or Route B): ");
        String route = sc.nextLine().trim();
        ArrayList<String> passengers = new ArrayList<>();
        String sql = "SELECT s.student_id,s.name,s.pickup_stop,b.bus_number FROM students s "
                   + "JOIN buses b ON s.bus_id=b.bus_id JOIN routes r ON b.route_id=r.route_id WHERE r.route_name=? ORDER BY s.pickup_stop";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, route);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) passengers.add(rs.getInt("student_id") + " | " + rs.getString("name")
                    + " | " + rs.getString("bus_number") + " | Stop: " + rs.getString("pickup_stop"));
            }
        }
        System.out.println("\n--- PASSENGERS: " + route + " ---");
        if (passengers.isEmpty()) System.out.println("No passengers found.");
        else for (String passenger : passengers) System.out.println(passenger);
    }

    private static void validateStop(Connection con, int busId, String stop) throws SQLException, InvalidStopException {
        String sql = "SELECT COUNT(*) FROM stops s JOIN buses b ON s.route_id=b.route_id WHERE b.bus_id=? AND LOWER(s.stop_name)=LOWER(?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, busId); ps.setString(2, stop);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) == 0) throw new InvalidStopException("Stop is not part of this bus route.");
            }
        }
    }

    private static void checkCapacity(Connection con, int busId) throws SQLException, BusCapacityException {
        String sql = "SELECT b.capacity,COUNT(s.student_id) total FROM buses b LEFT JOIN students s ON b.bus_id=s.bus_id WHERE b.bus_id=? GROUP BY b.bus_id,b.capacity";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, busId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new BusCapacityException("Bus not found.");
                if (rs.getInt("total") > rs.getInt("capacity")) throw new BusCapacityException("Bus is already over its passenger capacity.");
            }
        }
    }

    private static void checkNewStudentCapacity(Connection con, int busId) throws SQLException, BusCapacityException {
        String sql = "SELECT b.capacity,COUNT(s.student_id) total FROM buses b LEFT JOIN students s ON b.bus_id=s.bus_id WHERE b.bus_id=? GROUP BY b.bus_id,b.capacity";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, busId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new BusCapacityException("Bus not found.");
                if (rs.getInt("total") >= rs.getInt("capacity")) throw new BusCapacityException("Bus has reached its passenger capacity.");
            }
        }
    }

    private static void printRequest(ResultSet rs) throws SQLException {
        java.sql.Date end = rs.getDate("end_date");
        System.out.println("Request: " + rs.getInt("request_id") + " | Student: " + rs.getInt("student_id")
            + " | " + rs.getString("old_stop") + " -> " + rs.getString("new_stop")
            + " | " + rs.getString("request_type") + " | Start: " + rs.getDate("effective_date")
            + (end == null ? "" : " | End: " + end) + " | Status: " + rs.getString("status"));
    }

    private static int readInt(String message) {
        while (true) {
            System.out.print(message);
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
        }
    }

    private static LocalDate readDate(String message) {
        while (true) {
            System.out.print(message);
            try { return LocalDate.parse(sc.nextLine().trim()); }
            catch (Exception e) { System.out.println("Enter date as YYYY-MM-DD."); }
        }
    }
}

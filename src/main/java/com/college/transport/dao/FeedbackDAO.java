package com.college.transport.dao;

import com.college.transport.model.StudentFeedback;
import com.college.transport.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {

    private static final String BASE_SELECT =
            "SELECT f.id, f.student_name, f.student_roll_no, f.route_id, f.bus_id, f.travel_date, "
            + "f.rating, f.issue_category, f.comments, f.created_at, "
            + "r.route_code, r.route_name, b.bus_number "
            + "FROM student_feedback f "
            + "JOIN routes r ON f.route_id = r.id "
            + "LEFT JOIN buses b ON f.bus_id = b.id ";

    public List<StudentFeedback> findAll() throws SQLException {
        return findByFilters(null, null, null, null);
    }

    public List<StudentFeedback> findByFilters(Integer routeId, String issueCategory,
                                               LocalDate startDate, LocalDate endDate) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        if (routeId != null && routeId > 0) {
            sql.append("AND f.route_id = ? ");
        }
        if (issueCategory != null && !issueCategory.isBlank()) {
            sql.append("AND f.issue_category = ? ");
        }
        if (startDate != null) {
            sql.append("AND f.travel_date >= ? ");
        }
        if (endDate != null) {
            sql.append("AND f.travel_date <= ? ");
        }
        sql.append("ORDER BY f.travel_date DESC, f.id DESC");

        List<StudentFeedback> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (routeId != null && routeId > 0) {
                ps.setInt(idx++, routeId);
            }
            if (issueCategory != null && !issueCategory.isBlank()) {
                ps.setString(idx++, issueCategory);
            }
            if (startDate != null) {
                ps.setDate(idx++, Date.valueOf(startDate));
            }
            if (endDate != null) {
                ps.setDate(idx++, Date.valueOf(endDate));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public void create(StudentFeedback feedback) throws SQLException {
        String sql = "INSERT INTO student_feedback "
                + "(student_name, student_roll_no, route_id, bus_id, travel_date, rating, issue_category, comments) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, feedback.getStudentName());
            ps.setString(2, feedback.getStudentRollNo());
            ps.setInt(3, feedback.getRouteId());
            if (feedback.getBusId() != null && feedback.getBusId() > 0) {
                ps.setInt(4, feedback.getBusId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setDate(5, Date.valueOf(feedback.getTravelDate()));
            ps.setInt(6, feedback.getRating());
            ps.setString(7, feedback.getIssueCategory());
            ps.setString(8, feedback.getComments());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM student_feedback WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private StudentFeedback mapRow(ResultSet rs) throws SQLException {
        StudentFeedback f = new StudentFeedback();
        f.setId(rs.getInt("id"));
        f.setStudentName(rs.getString("student_name"));
        f.setStudentRollNo(rs.getString("student_roll_no"));
        f.setRouteId(rs.getInt("route_id"));
        f.setRouteCode(rs.getString("route_code"));
        f.setRouteName(rs.getString("route_name"));
        int busIdVal = rs.getInt("bus_id");
        f.setBusId(rs.wasNull() ? null : busIdVal);
        f.setBusNumber(rs.getString("bus_number"));
        Date td = rs.getDate("travel_date");
        if (td != null) {
            f.setTravelDate(td.toLocalDate());
        }
        f.setRating(rs.getInt("rating"));
        f.setIssueCategory(rs.getString("issue_category"));
        f.setComments(rs.getString("comments"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            f.setCreatedAt(ts.toLocalDateTime());
        }
        return f;
    }
}

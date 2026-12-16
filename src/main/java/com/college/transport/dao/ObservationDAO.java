package com.college.transport.dao;

import com.college.transport.model.DelayObservation;
import com.college.transport.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ObservationDAO {

    private static final String BASE_SELECT =
            "SELECT o.id, o.observation_date, o.route_id, o.bus_id, o.scheduled_time, o.actual_time, "
            + "o.delay_minutes, o.delay_status, o.traffic_level, o.weather_condition, o.delay_reason, "
            + "o.remarks, o.recorded_by, r.route_code, r.route_name, b.bus_number "
            + "FROM delay_observations o "
            + "JOIN routes r ON o.route_id = r.id "
            + "JOIN buses b ON o.bus_id = b.id ";

    public List<DelayObservation> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY o.observation_date DESC, r.route_code ASC";
        return queryList(sql, ps -> {});
    }

    public List<DelayObservation> findByFilters(Integer routeId, LocalDate startDate, LocalDate endDate) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        if (routeId != null && routeId > 0) {
            sql.append("AND o.route_id = ? ");
        }
        if (startDate != null) {
            sql.append("AND o.observation_date >= ? ");
        }
        if (endDate != null) {
            sql.append("AND o.observation_date <= ? ");
        }
        sql.append("ORDER BY o.observation_date DESC, r.route_code ASC");

        return queryList(sql.toString(), ps -> {
            int idx = 1;
            if (routeId != null && routeId > 0) {
                ps.setInt(idx++, routeId);
            }
            if (startDate != null) {
                ps.setDate(idx++, Date.valueOf(startDate));
            }
            if (endDate != null) {
                ps.setDate(idx++, Date.valueOf(endDate));
            }
        });
    }

    public LocalDate findLatestObservationDate() throws SQLException {
        String sql = "SELECT MAX(observation_date) AS max_date FROM delay_observations";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Date d = rs.getDate("max_date");
                if (d != null) {
                    return d.toLocalDate();
                }
            }
        }
        return LocalDate.now();
    }

    public void create(DelayObservation obs) throws SQLException {
        String sql = "INSERT INTO delay_observations "
                + "(observation_date, route_id, bus_id, scheduled_time, actual_time, delay_minutes, "
                + "delay_status, traffic_level, weather_condition, delay_reason, remarks, recorded_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(obs.getObservationDate()));
            ps.setInt(2, obs.getRouteId());
            ps.setInt(3, obs.getBusId());
            ps.setTime(4, Time.valueOf(obs.getScheduledTime()));
            ps.setTime(5, Time.valueOf(obs.getActualTime()));
            ps.setInt(6, obs.getDelayMinutes());
            ps.setString(7, obs.getDelayStatus());
            ps.setString(8, obs.getTrafficLevel());
            ps.setString(9, obs.getWeatherCondition());
            ps.setString(10, obs.getDelayReason());
            ps.setString(11, obs.getRemarks() != null ? obs.getRemarks() : "");
            ps.setString(12, obs.getRecordedBy() != null && !obs.getRecordedBy().isBlank()
                    ? obs.getRecordedBy() : "Transport Coordinator");
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM delay_observations WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @FunctionalInterface
    private interface StatementBinder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    private List<DelayObservation> queryList(String sql, StatementBinder binder) throws SQLException {
        List<DelayObservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            binder.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private DelayObservation mapRow(ResultSet rs) throws SQLException {
        DelayObservation o = new DelayObservation();
        o.setId(rs.getInt("id"));
        Date d = rs.getDate("observation_date");
        if (d != null) {
            o.setObservationDate(d.toLocalDate());
        }
        o.setRouteId(rs.getInt("route_id"));
        o.setRouteCode(rs.getString("route_code"));
        o.setRouteName(rs.getString("route_name"));
        o.setBusId(rs.getInt("bus_id"));
        o.setBusNumber(rs.getString("bus_number"));
        Time sched = rs.getTime("scheduled_time");
        if (sched != null) {
            o.setScheduledTime(sched.toLocalTime());
        }
        Time act = rs.getTime("actual_time");
        if (act != null) {
            o.setActualTime(act.toLocalTime());
        }
        o.setDelayMinutes(rs.getInt("delay_minutes"));
        o.setDelayStatus(rs.getString("delay_status"));
        o.setTrafficLevel(rs.getString("traffic_level"));
        o.setWeatherCondition(rs.getString("weather_condition"));
        o.setDelayReason(rs.getString("delay_reason"));
        o.setRemarks(rs.getString("remarks"));
        o.setRecordedBy(rs.getString("recorded_by"));
        return o;
    }
}

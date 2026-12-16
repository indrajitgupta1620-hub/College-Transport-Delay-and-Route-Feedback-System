package com.college.transport.dao;

import com.college.transport.model.Route;
import com.college.transport.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class RouteDAO {

    public List<Route> findAll() throws SQLException {
        String sql = "SELECT id, route_code, route_name, origin, destination, scheduled_arrival_time, "
                + "distance_km, stops_summary, delay_threshold_minutes, status "
                + "FROM routes ORDER BY route_code ASC";
        List<Route> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Route> findActive() throws SQLException {
        String sql = "SELECT id, route_code, route_name, origin, destination, scheduled_arrival_time, "
                + "distance_km, stops_summary, delay_threshold_minutes, status "
                + "FROM routes WHERE status = 'ACTIVE' ORDER BY route_code ASC";
        List<Route> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Route findById(int id) throws SQLException {
        String sql = "SELECT id, route_code, route_name, origin, destination, scheduled_arrival_time, "
                + "distance_km, stops_summary, delay_threshold_minutes, status "
                + "FROM routes WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void create(Route route) throws SQLException {
        String sql = "INSERT INTO routes (route_code, route_name, origin, destination, scheduled_arrival_time, "
                + "distance_km, stops_summary, delay_threshold_minutes, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, route);
            ps.executeUpdate();
        }
    }

    public void update(Route route) throws SQLException {
        String sql = "UPDATE routes SET route_code = ?, route_name = ?, origin = ?, destination = ?, "
                + "scheduled_arrival_time = ?, distance_km = ?, stops_summary = ?, "
                + "delay_threshold_minutes = ?, status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, route);
            ps.setInt(10, route.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM routes WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindParams(PreparedStatement ps, Route route) throws SQLException {
        ps.setString(1, route.getRouteCode());
        ps.setString(2, route.getRouteName());
        ps.setString(3, route.getOrigin());
        ps.setString(4, route.getDestination());
        ps.setTime(5, Time.valueOf(route.getScheduledArrivalTime()));
        ps.setDouble(6, route.getDistanceKm());
        ps.setString(7, route.getStopsSummary() != null ? route.getStopsSummary() : "");
        ps.setInt(8, route.getDelayThresholdMinutes());
        ps.setString(9, route.getStatus() != null ? route.getStatus() : "ACTIVE");
    }

    private Route mapRow(ResultSet rs) throws SQLException {
        Route r = new Route();
        r.setId(rs.getInt("id"));
        r.setRouteCode(rs.getString("route_code"));
        r.setRouteName(rs.getString("route_name"));
        r.setOrigin(rs.getString("origin"));
        r.setDestination(rs.getString("destination"));
        Time t = rs.getTime("scheduled_arrival_time");
        if (t != null) {
            r.setScheduledArrivalTime(t.toLocalTime());
        }
        r.setDistanceKm(rs.getDouble("distance_km"));
        r.setStopsSummary(rs.getString("stops_summary"));
        r.setDelayThresholdMinutes(rs.getInt("delay_threshold_minutes"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}

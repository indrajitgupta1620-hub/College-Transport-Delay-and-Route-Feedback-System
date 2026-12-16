package com.college.transport.dao;

import com.college.transport.model.Bus;
import com.college.transport.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {

    public List<Bus> findAll() throws SQLException {
        String sql = "SELECT b.id, b.bus_number, b.registration_no, b.capacity, b.driver_name, "
                + "b.driver_phone, b.route_id, b.status, r.route_code, r.route_name "
                + "FROM buses b LEFT JOIN routes r ON b.route_id = r.id "
                + "ORDER BY b.bus_number ASC";
        List<Bus> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Bus findById(int id) throws SQLException {
        String sql = "SELECT b.id, b.bus_number, b.registration_no, b.capacity, b.driver_name, "
                + "b.driver_phone, b.route_id, b.status, r.route_code, r.route_name "
                + "FROM buses b LEFT JOIN routes r ON b.route_id = r.id WHERE b.id = ?";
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

    public void create(Bus bus) throws SQLException {
        String sql = "INSERT INTO buses (bus_number, registration_no, capacity, driver_name, driver_phone, route_id, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, bus);
            ps.executeUpdate();
        }
    }

    public void update(Bus bus) throws SQLException {
        String sql = "UPDATE buses SET bus_number = ?, registration_no = ?, capacity = ?, "
                + "driver_name = ?, driver_phone = ?, route_id = ?, status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindParams(ps, bus);
            ps.setInt(8, bus.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM buses WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void bindParams(PreparedStatement ps, Bus bus) throws SQLException {
        ps.setString(1, bus.getBusNumber());
        ps.setString(2, bus.getRegistrationNo());
        ps.setInt(3, bus.getCapacity());
        ps.setString(4, bus.getDriverName());
        ps.setString(5, bus.getDriverPhone() != null ? bus.getDriverPhone() : "");
        if (bus.getRouteId() != null && bus.getRouteId() > 0) {
            ps.setInt(6, bus.getRouteId());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
        ps.setString(7, bus.getStatus() != null ? bus.getStatus() : "ACTIVE");
    }

    private Bus mapRow(ResultSet rs) throws SQLException {
        Bus b = new Bus();
        b.setId(rs.getInt("id"));
        b.setBusNumber(rs.getString("bus_number"));
        b.setRegistrationNo(rs.getString("registration_no"));
        b.setCapacity(rs.getInt("capacity"));
        b.setDriverName(rs.getString("driver_name"));
        b.setDriverPhone(rs.getString("driver_phone"));
        int routeIdVal = rs.getInt("route_id");
        b.setRouteId(rs.wasNull() ? null : routeIdVal);
        b.setRouteCode(rs.getString("route_code"));
        b.setRouteName(rs.getString("route_name"));
        b.setStatus(rs.getString("status"));
        return b;
    }
}

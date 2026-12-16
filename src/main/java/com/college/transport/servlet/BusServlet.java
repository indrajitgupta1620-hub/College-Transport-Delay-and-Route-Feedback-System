package com.college.transport.servlet;

import com.college.transport.dao.BusDAO;
import com.college.transport.model.Bus;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "BusServlet", urlPatterns = {"/buses"})
public class BusServlet extends HttpServlet {
    private final BusDAO busDAO = new BusDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/routes");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ServletUtil.trimParam(req, "action");
        try {
            if ("delete".equals(action)) {
                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if (id != null) {
                    busDAO.delete(id);
                    ServletUtil.setFlash(req, "success", "Bus removed successfully.");
                }
            } else {
                String busNumber = ServletUtil.trimParam(req, "busNumber").toUpperCase();
                String regNo = ServletUtil.trimParam(req, "registrationNo").toUpperCase();
                String driverName = ServletUtil.trimParam(req, "driverName");

                if (busNumber.isBlank() || regNo.isBlank() || driverName.isBlank()) {
                    ServletUtil.setFlash(req, "error", "Bus number, registration number, and driver name are required.");
                    resp.sendRedirect(req.getContextPath() + "/routes");
                    return;
                }

                Bus bus = new Bus();
                bus.setBusNumber(busNumber);
                bus.setRegistrationNo(regNo);
                bus.setCapacity(Math.max(10, ServletUtil.parseIntOrDefault(req.getParameter("capacity"), 50)));
                bus.setDriverName(driverName);
                bus.setDriverPhone(ServletUtil.trimParam(req, "driverPhone"));
                bus.setRouteId(ServletUtil.parseIntOrNull(req.getParameter("routeId")));
                String status = ServletUtil.trimParam(req, "status");
                bus.setStatus(status.isBlank() ? "ACTIVE" : status);

                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if ("update".equals(action) && id != null) {
                    bus.setId(id);
                    busDAO.update(bus);
                    ServletUtil.setFlash(req, "success", "Bus " + busNumber + " updated.");
                } else {
                    busDAO.create(bus);
                    ServletUtil.setFlash(req, "success", "Bus " + busNumber + " registered.");
                }
            }
        } catch (SQLException e) {
            ServletUtil.setFlash(req, "error", "Could not save bus: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/routes");
    }
}

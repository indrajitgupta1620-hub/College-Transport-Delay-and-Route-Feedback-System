package com.college.transport.servlet;

import com.college.transport.dao.BusDAO;
import com.college.transport.dao.RouteDAO;
import com.college.transport.model.Route;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;

@WebServlet(name = "RouteServlet", urlPatterns = {"/routes"})
public class RouteServlet extends HttpServlet {
    private final RouteDAO routeDAO = new RouteDAO();
    private final BusDAO busDAO = new BusDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        try {
            req.setAttribute("activeNav", "routes");
            req.setAttribute("routes", routeDAO.findAll());
            req.setAttribute("buses", busDAO.findAll());

            Integer editRouteId = ServletUtil.parseIntOrNull(req.getParameter("editRouteId"));
            if (editRouteId != null) {
                req.setAttribute("editRoute", routeDAO.findById(editRouteId));
            }
            Integer editBusId = ServletUtil.parseIntOrNull(req.getParameter("editBusId"));
            if (editBusId != null) {
                req.setAttribute("editBus", busDAO.findById(editBusId));
            }
        } catch (SQLException e) {
            req.setAttribute("dbError", "Database error loading routes and buses: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/buses_routes.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ServletUtil.trimParam(req, "action");
        try {
            if ("delete".equals(action)) {
                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if (id != null) {
                    routeDAO.delete(id);
                    ServletUtil.setFlash(req, "success", "Route deleted successfully.");
                }
            } else {
                Route route = new Route();
                String code = ServletUtil.trimParam(req, "routeCode").toUpperCase();
                String name = ServletUtil.trimParam(req, "routeName");
                String origin = ServletUtil.trimParam(req, "origin");
                String destination = ServletUtil.trimParam(req, "destination");
                LocalTime scheduled = ServletUtil.parseTimeOrNull(req.getParameter("scheduledArrivalTime"));

                if (code.isBlank() || name.isBlank() || origin.isBlank() || scheduled == null) {
                    ServletUtil.setFlash(req, "error", "Route code, name, origin, and scheduled arrival time are required.");
                    resp.sendRedirect(req.getContextPath() + "/routes");
                    return;
                }

                route.setRouteCode(code);
                route.setRouteName(name);
                route.setOrigin(origin);
                route.setDestination(destination.isBlank() ? "Main College Campus" : destination);
                route.setScheduledArrivalTime(scheduled);
                route.setDistanceKm(ServletUtil.parseDoubleOrDefault(req.getParameter("distanceKm"), 0.0));
                route.setStopsSummary(ServletUtil.trimParam(req, "stopsSummary"));
                route.setDelayThresholdMinutes(Math.max(0, ServletUtil.parseIntOrDefault(req.getParameter("delayThresholdMinutes"), 5)));
                String status = ServletUtil.trimParam(req, "status");
                route.setStatus(status.isBlank() ? "ACTIVE" : status);

                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if ("update".equals(action) && id != null) {
                    route.setId(id);
                    routeDAO.update(route);
                    ServletUtil.setFlash(req, "success", "Route " + code + " updated.");
                } else {
                    routeDAO.create(route);
                    ServletUtil.setFlash(req, "success", "Route " + code + " added.");
                }
            }
        } catch (SQLException e) {
            ServletUtil.setFlash(req, "error", "Could not save route: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/routes");
    }
}

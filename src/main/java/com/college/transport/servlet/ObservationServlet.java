package com.college.transport.servlet;

import com.college.transport.dao.BusDAO;
import com.college.transport.dao.ObservationDAO;
import com.college.transport.dao.RouteDAO;
import com.college.transport.model.DelayObservation;
import com.college.transport.model.Route;
import com.college.transport.util.DelayCalculator;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

@WebServlet(name = "ObservationServlet", urlPatterns = {"/observations"})
public class ObservationServlet extends HttpServlet {
    private final ObservationDAO observationDAO = new ObservationDAO();
    private final RouteDAO routeDAO = new RouteDAO();
    private final BusDAO busDAO = new BusDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        try {
            Integer routeId = ServletUtil.parseIntOrNull(req.getParameter("routeId"));
            LocalDate startDate = ServletUtil.parseDateOrNull(req.getParameter("startDate"));
            LocalDate endDate = ServletUtil.parseDateOrNull(req.getParameter("endDate"));

            req.setAttribute("activeNav", "observations");
            req.setAttribute("routes", routeDAO.findAll());
            req.setAttribute("buses", busDAO.findAll());
            req.setAttribute("observations", observationDAO.findByFilters(routeId, startDate, endDate));
            req.setAttribute("selectedRouteId", routeId);
            req.setAttribute("startDate", startDate != null ? startDate.toString() : "");
            req.setAttribute("endDate", endDate != null ? endDate.toString() : "");
            req.setAttribute("today", LocalDate.now().toString());
        } catch (SQLException e) {
            req.setAttribute("dbError", "Database error loading observations: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/observations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ServletUtil.trimParam(req, "action");
        try {
            if ("delete".equals(action)) {
                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if (id != null) {
                    observationDAO.delete(id);
                    ServletUtil.setFlash(req, "success", "Observation record deleted.");
                }
            } else {
                LocalDate obsDate = ServletUtil.parseDateOrNull(req.getParameter("observationDate"));
                Integer routeId = ServletUtil.parseIntOrNull(req.getParameter("routeId"));
                Integer busId = ServletUtil.parseIntOrNull(req.getParameter("busId"));
                LocalTime scheduled = ServletUtil.parseTimeOrNull(req.getParameter("scheduledTime"));
                LocalTime actual = ServletUtil.parseTimeOrNull(req.getParameter("actualTime"));

                if (obsDate == null || routeId == null || busId == null || actual == null) {
                    ServletUtil.setFlash(req, "error", "Date, route, bus, and actual arrival time are required.");
                    resp.sendRedirect(req.getContextPath() + "/observations");
                    return;
                }

                Route route = routeDAO.findById(routeId);
                if (route == null) {
                    ServletUtil.setFlash(req, "error", "Selected route does not exist.");
                    resp.sendRedirect(req.getContextPath() + "/observations");
                    return;
                }
                if (scheduled == null) {
                    scheduled = route.getScheduledArrivalTime();
                }

                int delayMinutes = DelayCalculator.calculateDelayMinutes(scheduled, actual);
                String status = DelayCalculator.classifyObservation(delayMinutes, route.getDelayThresholdMinutes());

                DelayObservation obs = new DelayObservation();
                obs.setObservationDate(obsDate);
                obs.setRouteId(routeId);
                obs.setBusId(busId);
                obs.setScheduledTime(scheduled);
                obs.setActualTime(actual);
                obs.setDelayMinutes(delayMinutes);
                obs.setDelayStatus(status);

                String traffic = ServletUtil.trimParam(req, "trafficLevel");
                obs.setTrafficLevel(traffic.isBlank() ? "MODERATE" : traffic);

                String weather = ServletUtil.trimParam(req, "weatherCondition");
                obs.setWeatherCondition(weather.isBlank() ? "Clear" : weather);

                String reason = ServletUtil.trimParam(req, "delayReason");
                if (delayMinutes <= route.getDelayThresholdMinutes() && reason.isBlank()) {
                    reason = "None";
                } else if (reason.isBlank()) {
                    reason = "Traffic Congestion";
                }
                obs.setDelayReason(reason);
                obs.setRemarks(ServletUtil.trimParam(req, "remarks"));
                obs.setRecordedBy(ServletUtil.trimParam(req, "recordedBy"));

                observationDAO.create(obs);
                ServletUtil.setFlash(req, "success",
                        "Observation recorded for " + route.getRouteCode() + " (" + delayMinutes + " min variance, " + status + ").");
            }
        } catch (SQLException e) {
            ServletUtil.setFlash(req, "error", "Could not save observation: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/observations");
    }
}

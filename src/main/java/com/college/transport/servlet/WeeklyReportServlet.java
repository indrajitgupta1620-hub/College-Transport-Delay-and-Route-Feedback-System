package com.college.transport.servlet;

import com.college.transport.dao.ObservationDAO;
import com.college.transport.model.WeeklyReport;
import com.college.transport.service.TransportAnalyticsService;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet(name = "WeeklyReportServlet", urlPatterns = {"/reports"})
public class WeeklyReportServlet extends HttpServlet {
    private final TransportAnalyticsService analyticsService = new TransportAnalyticsService();
    private final ObservationDAO observationDAO = new ObservationDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        try {
            LocalDate endDate = ServletUtil.parseDateOrNull(req.getParameter("endDate"));
            LocalDate startDate = ServletUtil.parseDateOrNull(req.getParameter("startDate"));
            if (startDate == null && endDate == null) {
                LocalDate latest = observationDAO.findLatestObservationDate();
                endDate = latest;
                startDate = latest.minusDays(6);
            } else if (startDate != null && endDate == null) {
                endDate = startDate.plusDays(6);
            } else if (startDate == null) {
                startDate = endDate.minusDays(6);
            }

            WeeklyReport report = analyticsService.generateReportFromDb(startDate, endDate);

            if ("csv".equalsIgnoreCase(req.getParameter("format"))) {
                String filename = "weekly-transport-report-" + startDate + "-to-" + endDate + ".csv";
                resp.setContentType("text/csv; charset=UTF-8");
                resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
                try (PrintWriter out = resp.getWriter()) {
                    out.write(analyticsService.buildCsvReport(report));
                }
                return;
            }

            req.setAttribute("activeNav", "reports");
            req.setAttribute("report", report);
            req.setAttribute("startDate", startDate.toString());
            req.setAttribute("endDate", endDate.toString());
        } catch (SQLException e) {
            req.setAttribute("dbError", "Database error generating weekly report: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/weekly_report.jsp").forward(req, resp);
    }
}

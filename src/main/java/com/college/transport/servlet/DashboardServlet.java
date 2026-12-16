package com.college.transport.servlet;

import com.college.transport.dao.BusDAO;
import com.college.transport.dao.FeedbackDAO;
import com.college.transport.dao.ObservationDAO;
import com.college.transport.model.DelayObservation;
import com.college.transport.model.RoutePerformance;
import com.college.transport.model.StudentFeedback;
import com.college.transport.model.WeeklyReport;
import com.college.transport.service.TransportAnalyticsService;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {
    private final TransportAnalyticsService analyticsService = new TransportAnalyticsService();
    private final BusDAO busDAO = new BusDAO();
    private final ObservationDAO observationDAO = new ObservationDAO();
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        try {
            WeeklyReport overallReport = analyticsService.generateReportFromDb(null, null);
            List<RoutePerformance> delayedRoutes = new ArrayList<>();
            for (RoutePerformance rp : overallReport.getRoutePerformances()) {
                if (rp.isFrequentlyDelayed()) {
                    delayedRoutes.add(rp);
                }
            }

            List<DelayObservation> allObs = observationDAO.findAll();
            List<DelayObservation> recentObs = allObs.size() > 6 ? allObs.subList(0, 6) : allObs;

            List<StudentFeedback> allFb = feedbackDAO.findAll();
            List<StudentFeedback> recentFb = allFb.size() > 5 ? allFb.subList(0, 5) : allFb;

            req.setAttribute("activeNav", "dashboard");
            req.setAttribute("report", overallReport);
            req.setAttribute("delayedRoutes", delayedRoutes);
            req.setAttribute("busCount", busDAO.findAll().size());
            req.setAttribute("routeCount", overallReport.getRoutePerformances().size());
            req.setAttribute("recentObservations", recentObs);
            req.setAttribute("recentFeedbacks", recentFb);
        } catch (SQLException e) {
            req.setAttribute("dbError", "Unable to load transport analytics from MySQL: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}

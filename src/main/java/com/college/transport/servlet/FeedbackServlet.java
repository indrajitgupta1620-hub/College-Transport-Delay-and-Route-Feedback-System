package com.college.transport.servlet;

import com.college.transport.dao.BusDAO;
import com.college.transport.dao.FeedbackDAO;
import com.college.transport.dao.RouteDAO;
import com.college.transport.model.StudentFeedback;
import com.college.transport.util.ServletUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "FeedbackServlet", urlPatterns = {"/feedback"})
public class FeedbackServlet extends HttpServlet {
    private final FeedbackDAO feedbackDAO = new FeedbackDAO();
    private final RouteDAO routeDAO = new RouteDAO();
    private final BusDAO busDAO = new BusDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        try {
            Integer routeId = ServletUtil.parseIntOrNull(req.getParameter("routeId"));
            String issueCategory = ServletUtil.trimParam(req, "issueCategory");

            List<StudentFeedback> list = feedbackDAO.findByFilters(routeId, issueCategory, null, null);
            Map<String, Integer> issueBreakdown = new LinkedHashMap<>();
            for (StudentFeedback fb : list) {
                issueBreakdown.merge(fb.getIssueCategory(), 1, Integer::sum);
            }

            req.setAttribute("activeNav", "feedback");
            req.setAttribute("routes", routeDAO.findAll());
            req.setAttribute("buses", busDAO.findAll());
            req.setAttribute("feedbacks", list);
            req.setAttribute("issueBreakdown", issueBreakdown);
            req.setAttribute("selectedRouteId", routeId);
            req.setAttribute("selectedIssue", issueCategory);
            req.setAttribute("today", LocalDate.now().toString());
        } catch (SQLException e) {
            req.setAttribute("dbError", "Database error loading student feedback: " + e.getMessage());
        }
        req.getRequestDispatcher("/WEB-INF/views/feedback.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = ServletUtil.trimParam(req, "action");
        try {
            if ("delete".equals(action)) {
                Integer id = ServletUtil.parseIntOrNull(req.getParameter("id"));
                if (id != null) {
                    feedbackDAO.delete(id);
                    ServletUtil.setFlash(req, "success", "Feedback entry removed.");
                }
            } else {
                String studentName = ServletUtil.trimParam(req, "studentName");
                String rollNo = ServletUtil.trimParam(req, "studentRollNo").toUpperCase();
                Integer routeId = ServletUtil.parseIntOrNull(req.getParameter("routeId"));
                LocalDate travelDate = ServletUtil.parseDateOrNull(req.getParameter("travelDate"));
                int rating = ServletUtil.parseIntOrDefault(req.getParameter("rating"), 3);
                String issueCategory = ServletUtil.trimParam(req, "issueCategory");
                String comments = ServletUtil.trimParam(req, "comments");

                if (studentName.isBlank() || rollNo.isBlank() || routeId == null || travelDate == null || comments.isBlank()) {
                    ServletUtil.setFlash(req, "error", "Student name, roll number, route, travel date, and comments are required.");
                    resp.sendRedirect(req.getContextPath() + "/feedback");
                    return;
                }

                StudentFeedback fb = new StudentFeedback();
                fb.setStudentName(studentName);
                fb.setStudentRollNo(rollNo);
                fb.setRouteId(routeId);
                fb.setBusId(ServletUtil.parseIntOrNull(req.getParameter("busId")));
                fb.setTravelDate(travelDate);
                fb.setRating(Math.min(5, Math.max(1, rating)));
                fb.setIssueCategory(issueCategory.isBlank() ? "Traffic Congestion" : issueCategory);
                fb.setComments(comments);

                feedbackDAO.create(fb);
                ServletUtil.setFlash(req, "success", "Thank you! Your route feedback has been recorded.");
            }
        } catch (SQLException e) {
            ServletUtil.setFlash(req, "error", "Could not submit feedback: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/feedback");
    }
}

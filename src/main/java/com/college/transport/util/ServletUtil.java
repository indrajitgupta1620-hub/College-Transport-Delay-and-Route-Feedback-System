package com.college.transport.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.time.LocalDate;
import java.time.LocalTime;

public final class ServletUtil {
    private ServletUtil() {
    }

    public static void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    public static void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object type = session.getAttribute("flashType");
            Object msg = session.getAttribute("flashMessage");
            if (type != null && msg != null) {
                req.setAttribute("flashType", type);
                req.setAttribute("flashMessage", msg);
                session.removeAttribute("flashType");
                session.removeAttribute("flashMessage");
            }
        }
    }

    public static String trimParam(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        return val != null ? val.trim() : "";
    }

    public static Integer parseIntOrNull(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static int parseIntOrDefault(String val, int fallback) {
        Integer parsed = parseIntOrNull(val);
        return parsed != null ? parsed : fallback;
    }

    public static double parseDoubleOrDefault(String val, double fallback) {
        if (val == null || val.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static LocalDate parseDateOrNull(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(val.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalTime parseTimeOrNull(String val) {
        if (val == null || val.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(val.trim());
        } catch (Exception e) {
            return null;
        }
    }
}

package com.college.transport;

import com.college.transport.model.DailyComparisonRow;
import com.college.transport.model.DelayObservation;
import com.college.transport.model.Route;
import com.college.transport.model.RoutePerformance;
import com.college.transport.model.StudentFeedback;
import com.college.transport.model.WeeklyReport;
import com.college.transport.service.TransportAnalyticsService;
import com.college.transport.util.DelayCalculator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TransportAnalyticsServiceTest {
    public static void main(String[] args) {
        testFiveDayReportAndDelayIdentification();
        testLessThanFiveDaysFlag();
        System.out.println("TransportAnalyticsServiceTest: all assertions passed.");
    }

    private static void testFiveDayReportAndDelayIdentification() {
        Route r1 = createRoute(1, "R-101", "North City Express", LocalTime.of(8, 30));
        Route r2 = createRoute(2, "R-104", "Tech Park Corridor", LocalTime.of(8, 25));

        LocalDate d1 = LocalDate.of(2026, 12, 10);
        LocalDate d2 = LocalDate.of(2026, 12, 11);
        LocalDate d3 = LocalDate.of(2026, 12, 12);
        LocalDate d4 = LocalDate.of(2026, 12, 13);
        LocalDate d5 = LocalDate.of(2026, 12, 14);

        List<DelayObservation> observations = List.of(
                obs(r1, d1, LocalTime.of(8, 45), "Highway Construction"),
                obs(r1, d2, LocalTime.of(8, 50), "Highway Construction"),
                obs(r1, d3, LocalTime.of(8, 42), "Signal Congestion"),
                obs(r1, d4, LocalTime.of(8, 48), "Highway Construction"),
                obs(r1, d5, LocalTime.of(8, 55), "Highway Construction"),

                obs(r2, d1, LocalTime.of(8, 24), "None"),
                obs(r2, d2, LocalTime.of(8, 25), "None"),
                obs(r2, d3, LocalTime.of(8, 26), "None"),
                obs(r2, d4, LocalTime.of(8, 25), "None"),
                obs(r2, d5, LocalTime.of(8, 30), "None")
        );

        StudentFeedback fb1 = new StudentFeedback();
        fb1.setRouteId(1);
        fb1.setTravelDate(d1);
        fb1.setRating(2);
        fb1.setIssueCategory("Traffic Congestion");

        StudentFeedback fb2 = new StudentFeedback();
        fb2.setRouteId(2);
        fb2.setTravelDate(d2);
        fb2.setRating(5);
        fb2.setIssueCategory("Punctual Service");

        TransportAnalyticsService service = new TransportAnalyticsService(null, null, null);
        WeeklyReport report = service.buildWeeklyReport(List.of(r1, r2), observations, List.of(fb1, fb2), d1, d5);

        assertTrue(report.isMeetsFiveDayRequirement(), "5 days observed should satisfy 5-day requirement");
        assertEquals(5, report.getObservedDaysCount(), "observed days count");
        assertEquals(10, report.getTotalObservations(), "total observations");
        assertEquals(1, report.getFrequentlyDelayedRouteCount(), "frequently delayed count");
        assertEquals(5, report.getComparisonDates().size(), "comparison dates size");

        RoutePerformance topDelayed = report.getRoutePerformances().get(0);
        assertEquals("R-101", topDelayed.getRouteCode(), "most delayed route sorted first");
        assertEquals(18.0, topDelayed.getAvgDelayMinutes(), "R-101 avg delay");
        assertEquals(100.0, topDelayed.getDelayFrequencyPercentage(), "R-101 delay freq");
        assertTrue(topDelayed.isFrequentlyDelayed(), "R-101 flagged as frequently delayed");
        assertEquals("Highway Construction", topDelayed.getTopDelayReason(), "R-101 top delay reason");
        assertEquals("Traffic Congestion", topDelayed.getTopFeedbackIssue(), "R-101 top feedback issue");

        RoutePerformance reliable = report.getRoutePerformances().get(1);
        assertEquals("R-104", reliable.getRouteCode(), "second route R-104");
        assertEquals(1.0, reliable.getAvgDelayMinutes(), "R-104 avg delay");
        assertEquals(100.0, reliable.getOnTimePercentage(), "R-104 on-time percentage");
        assertTrue(!reliable.isFrequentlyDelayed(), "R-104 should not be flagged as delayed");

        DailyComparisonRow row1 = report.getComparisonRows().get(0);
        assertEquals("R-101", row1.getRouteCode(), "comparison row 1 code");
        assertEquals(5, row1.getObservationsByDate().size(), "comparison row 1 has 5 day cells");

        String csv = service.buildCsvReport(report);
        assertTrue(csv.contains("R-101"), "CSV includes R-101");
        assertTrue(csv.contains("Highway Construction"), "CSV includes top delay reason");
    }

    private static void testLessThanFiveDaysFlag() {
        Route r1 = createRoute(1, "R-101", "North City Express", LocalTime.of(8, 30));
        LocalDate d1 = LocalDate.of(2026, 12, 10);
        LocalDate d2 = LocalDate.of(2026, 12, 11);

        List<DelayObservation> observations = List.of(
                obs(r1, d1, LocalTime.of(8, 45), "Traffic"),
                obs(r1, d2, LocalTime.of(8, 40), "Traffic")
        );

        TransportAnalyticsService service = new TransportAnalyticsService(null, null, null);
        WeeklyReport report = service.buildWeeklyReport(List.of(r1), observations, List.of(), d1, d2);
        assertTrue(!report.isMeetsFiveDayRequirement(), "2 days should not satisfy 5-day requirement");
        assertEquals(2, report.getObservedDaysCount(), "observed days count for 2 days");
    }

    private static Route createRoute(int id, String code, String name, LocalTime sched) {
        Route r = new Route();
        r.setId(id);
        r.setRouteCode(code);
        r.setRouteName(name);
        r.setOrigin("Origin");
        r.setScheduledArrivalTime(sched);
        r.setDelayThresholdMinutes(5);
        return r;
    }

    private static DelayObservation obs(Route r, LocalDate date, LocalTime actual, String reason) {
        DelayObservation o = new DelayObservation();
        o.setRouteId(r.getId());
        o.setRouteCode(r.getRouteCode());
        o.setRouteName(r.getRouteName());
        o.setObservationDate(date);
        o.setScheduledTime(r.getScheduledArrivalTime());
        o.setActualTime(actual);
        int delay = DelayCalculator.calculateDelayMinutes(r.getScheduledArrivalTime(), actual);
        o.setDelayMinutes(delay);
        o.setDelayStatus(DelayCalculator.classifyObservation(delay, r.getDelayThresholdMinutes()));
        o.setDelayReason(reason);
        return o;
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }
}

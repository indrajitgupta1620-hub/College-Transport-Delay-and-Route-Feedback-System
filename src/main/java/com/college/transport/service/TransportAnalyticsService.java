package com.college.transport.service;

import com.college.transport.dao.FeedbackDAO;
import com.college.transport.dao.ObservationDAO;
import com.college.transport.dao.RouteDAO;
import com.college.transport.model.DailyComparisonRow;
import com.college.transport.model.DelayObservation;
import com.college.transport.model.Route;
import com.college.transport.model.RoutePerformance;
import com.college.transport.model.StudentFeedback;
import com.college.transport.model.WeeklyReport;
import com.college.transport.util.DelayCalculator;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Computes route delay averages, identifies frequently delayed routes,
 * compares multi-day scheduled vs. actual arrival timings, and generates weekly reports.
 */
public class TransportAnalyticsService {
    private final RouteDAO routeDAO;
    private final ObservationDAO observationDAO;
    private final FeedbackDAO feedbackDAO;

    public TransportAnalyticsService() {
        this(new RouteDAO(), new ObservationDAO(), new FeedbackDAO());
    }

    public TransportAnalyticsService(RouteDAO routeDAO, ObservationDAO observationDAO, FeedbackDAO feedbackDAO) {
        this.routeDAO = routeDAO;
        this.observationDAO = observationDAO;
        this.feedbackDAO = feedbackDAO;
    }

    public WeeklyReport generateReportFromDb(LocalDate startDate, LocalDate endDate) throws SQLException {
        List<Route> routes = routeDAO.findAll();
        List<DelayObservation> observations = observationDAO.findByFilters(null, startDate, endDate);
        List<StudentFeedback> feedbacks = feedbackDAO.findByFilters(null, null, startDate, endDate);
        return buildWeeklyReport(routes, observations, feedbacks, startDate, endDate);
    }

    public WeeklyReport buildWeeklyReport(List<Route> routes,
                                          List<DelayObservation> allObservations,
                                          List<StudentFeedback> allFeedbacks,
                                          LocalDate startDate,
                                          LocalDate endDate) {
        List<DelayObservation> observations = filterObservationsByDate(allObservations, startDate, endDate);
        List<StudentFeedback> feedbacks = filterFeedbackByDate(allFeedbacks, startDate, endDate);

        Map<Integer, List<DelayObservation>> obsByRoute = new HashMap<>();
        Map<LocalDate, List<DelayObservation>> obsByDate = new HashMap<>();
        TreeSet<LocalDate> sortedDates = new TreeSet<>();

        for (DelayObservation obs : observations) {
            obsByRoute.computeIfAbsent(obs.getRouteId(), k -> new ArrayList<>()).add(obs);
            if (obs.getObservationDate() != null) {
                obsByDate.computeIfAbsent(obs.getObservationDate(), k -> new ArrayList<>()).add(obs);
                sortedDates.add(obs.getObservationDate());
            }
        }

        Map<Integer, List<StudentFeedback>> fbByRoute = new HashMap<>();
        for (StudentFeedback fb : feedbacks) {
            fbByRoute.computeIfAbsent(fb.getRouteId(), k -> new ArrayList<>()).add(fb);
        }

        Map<Integer, Route> routeMap = new LinkedHashMap<>();
        for (Route r : routes) {
            routeMap.put(r.getId(), r);
        }

        List<RoutePerformance> performances = new ArrayList<>();
        int totalOnTime = 0;
        long totalDelaySum = 0;
        int frequentlyDelayedCount = 0;

        for (Route route : routes) {
            List<DelayObservation> routeObs = obsByRoute.getOrDefault(route.getId(), List.of());
            List<StudentFeedback> routeFb = fbByRoute.getOrDefault(route.getId(), List.of());
            RoutePerformance perf = computeRoutePerformance(route, routeObs, routeFb);
            performances.add(perf);

            totalOnTime += perf.getOnTimeCount();
            for (DelayObservation o : routeObs) {
                totalDelaySum += o.getDelayMinutes();
            }
            if (perf.isFrequentlyDelayed()) {
                frequentlyDelayedCount++;
            }
        }

        performances.sort(Comparator.comparingDouble(RoutePerformance::getAvgDelayMinutes).reversed()
                .thenComparing(RoutePerformance::getRouteCode));

        List<WeeklyReport.DailySummary> dailySummaries = new ArrayList<>();
        for (LocalDate date : sortedDates) {
            List<DelayObservation> dayObs = obsByDate.getOrDefault(date, List.of());
            WeeklyReport.DailySummary ds = new WeeklyReport.DailySummary();
            ds.setDate(date);
            ds.setObservationCount(dayObs.size());
            long dayDelaySum = 0;
            int dayDelayed = 0;
            int dayOnTime = 0;
            for (DelayObservation o : dayObs) {
                dayDelaySum += o.getDelayMinutes();
                Route r = routeMap.get(o.getRouteId());
                int threshold = r != null ? r.getDelayThresholdMinutes() : DelayCalculator.DEFAULT_THRESHOLD_MINUTES;
                if (o.getDelayMinutes() > threshold) {
                    dayDelayed++;
                } else {
                    dayOnTime++;
                }
            }
            ds.setDelayedCount(dayDelayed);
            ds.setAvgDelayMinutes(dayObs.isEmpty() ? 0.0 : roundOneDecimal((double) dayDelaySum / dayObs.size()));
            ds.setOnTimePercentage(dayObs.isEmpty() ? 0.0 : roundOneDecimal((dayOnTime * 100.0) / dayObs.size()));
            dailySummaries.add(ds);
        }

        List<LocalDate> comparisonDates = new ArrayList<>(sortedDates);
        List<DailyComparisonRow> comparisonRows = new ArrayList<>();
        for (RoutePerformance perf : performances) {
            DailyComparisonRow row = new DailyComparisonRow();
            row.setRouteId(perf.getRouteId());
            row.setRouteCode(perf.getRouteCode());
            row.setRouteName(perf.getRouteName());
            row.setScheduledTime(perf.getScheduledArrivalTime());
            row.setAvgDelayMinutes(perf.getAvgDelayMinutes());
            row.setDaysObserved(perf.getObservationCount());
            row.setDaysDelayed(perf.getDelayedCount());

            Map<LocalDate, DelayObservation> map = new LinkedHashMap<>();
            for (DelayObservation o : obsByRoute.getOrDefault(perf.getRouteId(), List.of())) {
                map.put(o.getObservationDate(), o);
            }
            row.setObservationsByDate(map);
            comparisonRows.add(row);
        }

        WeeklyReport report = new WeeklyReport();
        report.setStartDate(startDate != null ? startDate : (sortedDates.isEmpty() ? LocalDate.now().minusDays(6) : sortedDates.first()));
        report.setEndDate(endDate != null ? endDate : (sortedDates.isEmpty() ? LocalDate.now() : sortedDates.last()));
        report.setObservedDaysCount(sortedDates.size());
        report.setMeetsFiveDayRequirement(sortedDates.size() >= 5);
        report.setTotalObservations(observations.size());
        report.setOverallAvgDelayMinutes(observations.isEmpty() ? 0.0 : roundOneDecimal((double) totalDelaySum / observations.size()));
        report.setOverallOnTimePercentage(observations.isEmpty() ? 0.0 : roundOneDecimal((totalOnTime * 100.0) / observations.size()));
        report.setFrequentlyDelayedRouteCount(frequentlyDelayedCount);
        report.setTotalFeedbackCount(feedbacks.size());

        double fbRatingSum = 0;
        for (StudentFeedback fb : feedbacks) {
            fbRatingSum += fb.getRating();
        }
        report.setOverallFeedbackRating(feedbacks.isEmpty() ? 0.0 : roundOneDecimal(fbRatingSum / feedbacks.size()));
        report.setRoutePerformances(performances);
        report.setDailySummaries(dailySummaries);
        report.setComparisonDates(comparisonDates);
        report.setComparisonRows(comparisonRows);
        return report;
    }

    private RoutePerformance computeRoutePerformance(Route route,
                                                     List<DelayObservation> routeObs,
                                                     List<StudentFeedback> routeFb) {
        RoutePerformance perf = new RoutePerformance();
        perf.setRouteId(route.getId());
        perf.setRouteCode(route.getRouteCode());
        perf.setRouteName(route.getRouteName());
        perf.setOrigin(route.getOrigin());
        perf.setScheduledArrivalTime(route.getScheduledArrivalTime());
        perf.setDelayThresholdMinutes(route.getDelayThresholdMinutes());

        int count = routeObs.size();
        perf.setObservationCount(count);

        if (count > 0) {
            long sum = 0;
            int max = Integer.MIN_VALUE;
            int min = Integer.MAX_VALUE;
            int onTime = 0;
            int delayed = 0;
            int severe = 0;
            Map<String, Integer> reasonCounts = new HashMap<>();

            for (DelayObservation o : routeObs) {
                int d = o.getDelayMinutes();
                sum += d;
                if (d > max) max = d;
                if (d < min) min = d;

                if (d <= route.getDelayThresholdMinutes()) {
                    onTime++;
                } else {
                    delayed++;
                }
                if (d >= DelayCalculator.SEVERE_DELAY_MINUTES) {
                    severe++;
                }
                String reason = o.getDelayReason();
                if (reason != null && !reason.isBlank() && !"None".equalsIgnoreCase(reason)) {
                    reasonCounts.merge(reason, 1, Integer::sum);
                }
            }

            double avgDelay = roundOneDecimal((double) sum / count);
            double onTimePct = roundOneDecimal((onTime * 100.0) / count);
            double delayFreqPct = roundOneDecimal((delayed * 100.0) / count);

            perf.setAvgDelayMinutes(avgDelay);
            perf.setMaxDelayMinutes(max);
            perf.setMinDelayMinutes(min);
            perf.setOnTimeCount(onTime);
            perf.setDelayedCount(delayed);
            perf.setSevereDelayCount(severe);
            perf.setOnTimePercentage(onTimePct);
            perf.setDelayFrequencyPercentage(delayFreqPct);
            perf.setTopDelayReason(findTopKey(reasonCounts, "None"));
        } else {
            perf.setTopDelayReason("No Data");
        }

        perf.setFeedbackCount(routeFb.size());
        if (!routeFb.isEmpty()) {
            double ratingSum = 0;
            Map<String, Integer> issueCounts = new HashMap<>();
            Map<String, Integer> allIssues = new HashMap<>();
            for (StudentFeedback fb : routeFb) {
                ratingSum += fb.getRating();
                String cat = fb.getIssueCategory();
                if (cat != null && !cat.isBlank()) {
                    allIssues.merge(cat, 1, Integer::sum);
                    if (!"Punctual Service".equalsIgnoreCase(cat)) {
                        issueCounts.merge(cat, 1, Integer::sum);
                    }
                }
            }
            perf.setAvgFeedbackRating(roundOneDecimal(ratingSum / routeFb.size()));
            String topIssue = findTopKey(issueCounts, findTopKey(allIssues, "None"));
            perf.setTopFeedbackIssue(topIssue);
        } else {
            perf.setTopFeedbackIssue("No Feedback");
        }

        String classification = DelayCalculator.classifyRoutePerformance(
                perf.getAvgDelayMinutes(), perf.getDelayFrequencyPercentage(), count);
        perf.setClassification(classification);
        perf.setFrequentlyDelayed(DelayCalculator.isFrequentlyDelayedClassification(classification));
        perf.setRecommendation(DelayCalculator.buildRecommendation(
                classification, perf.getTopDelayReason(), perf.getTopFeedbackIssue(), perf.getAvgDelayMinutes()));

        return perf;
    }

    public String buildCsvReport(WeeklyReport report) {
        StringBuilder sb = new StringBuilder();
        sb.append("Weekly Transport Performance Report,")
                .append(report.getStartDate()).append(" to ").append(report.getEndDate()).append("\n");
        sb.append("Observed Days,").append(report.getObservedDaysCount())
                .append(",Total Observations,").append(report.getTotalObservations())
                .append(",Overall Avg Delay (min),").append(report.getOverallAvgDelayMinutes())
                .append(",Overall On-Time %,").append(report.getOverallOnTimePercentage()).append("\n\n");

        sb.append("Route Code,Route Name,Scheduled Arrival,Avg Actual Arrival,Observations,Avg Delay (min),")
                .append("Max Delay (min),On-Time %,Delay Frequency %,Status,Top Delay Reason,Top Student Issue,Avg Rating,Recommendation\n");

        for (RoutePerformance rp : report.getRoutePerformances()) {
            sb.append(csv(rp.getRouteCode())).append(',')
                    .append(csv(rp.getRouteName())).append(',')
                    .append(csv(rp.getScheduledTimeFormatted())).append(',')
                    .append(csv(rp.getAvgActualTimeFormatted())).append(',')
                    .append(rp.getObservationCount()).append(',')
                    .append(rp.getAvgDelayMinutes()).append(',')
                    .append(rp.getMaxDelayMinutes()).append(',')
                    .append(rp.getOnTimePercentage()).append(',')
                    .append(rp.getDelayFrequencyPercentage()).append(',')
                    .append(csv(rp.getClassification())).append(',')
                    .append(csv(rp.getTopDelayReason())).append(',')
                    .append(csv(rp.getTopFeedbackIssue())).append(',')
                    .append(rp.getAvgFeedbackRating()).append(',')
                    .append(csv(rp.getRecommendation())).append('\n');
        }
        return sb.toString();
    }

    private static List<DelayObservation> filterObservationsByDate(List<DelayObservation> list,
                                                                   LocalDate startDate,
                                                                   LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return list;
        }
        List<DelayObservation> filtered = new ArrayList<>();
        for (DelayObservation o : list) {
            LocalDate d = o.getObservationDate();
            if (d == null) continue;
            if (startDate != null && d.isBefore(startDate)) continue;
            if (endDate != null && d.isAfter(endDate)) continue;
            filtered.add(o);
        }
        return filtered;
    }

    private static List<StudentFeedback> filterFeedbackByDate(List<StudentFeedback> list,
                                                            LocalDate startDate,
                                                            LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return list;
        }
        List<StudentFeedback> filtered = new ArrayList<>();
        for (StudentFeedback f : list) {
            LocalDate d = f.getTravelDate();
            if (d == null) continue;
            if (startDate != null && d.isBefore(startDate)) continue;
            if (endDate != null && d.isAfter(endDate)) continue;
            filtered.add(f);
        }
        return filtered;
    }

    private static String findTopKey(Map<String, Integer> counts, String fallback) {
        String best = fallback;
        int bestCount = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (e.getValue() > bestCount) {
                bestCount = e.getValue();
                best = e.getKey();
            }
        }
        return best;
    }

    private static double roundOneDecimal(double val) {
        return Math.round(val * 10.0) / 10.0;
    }

    private static String csv(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}

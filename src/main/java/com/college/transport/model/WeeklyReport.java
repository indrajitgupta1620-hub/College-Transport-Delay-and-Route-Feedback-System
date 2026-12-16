package com.college.transport.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WeeklyReport {
    public static class DailySummary {
        private LocalDate date;
        private int observationCount;
        private double avgDelayMinutes;
        private int delayedCount;
        private double onTimePercentage;

        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }

        public int getObservationCount() { return observationCount; }
        public void setObservationCount(int observationCount) { this.observationCount = observationCount; }

        public double getAvgDelayMinutes() { return avgDelayMinutes; }
        public void setAvgDelayMinutes(double avgDelayMinutes) { this.avgDelayMinutes = avgDelayMinutes; }

        public int getDelayedCount() { return delayedCount; }
        public void setDelayedCount(int delayedCount) { this.delayedCount = delayedCount; }

        public double getOnTimePercentage() { return onTimePercentage; }
        public void setOnTimePercentage(double onTimePercentage) { this.onTimePercentage = onTimePercentage; }
    }

    private LocalDate startDate;
    private LocalDate endDate;
    private int observedDaysCount;
    private int totalObservations;
    private double overallAvgDelayMinutes;
    private double overallOnTimePercentage;
    private int frequentlyDelayedRouteCount;
    private int totalFeedbackCount;
    private double overallFeedbackRating;
    private boolean meetsFiveDayRequirement;

    private List<RoutePerformance> routePerformances = new ArrayList<>();
    private List<DailySummary> dailySummaries = new ArrayList<>();
    private List<LocalDate> comparisonDates = new ArrayList<>();
    private List<DailyComparisonRow> comparisonRows = new ArrayList<>();

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public int getObservedDaysCount() { return observedDaysCount; }
    public void setObservedDaysCount(int observedDaysCount) { this.observedDaysCount = observedDaysCount; }

    public int getTotalObservations() { return totalObservations; }
    public void setTotalObservations(int totalObservations) { this.totalObservations = totalObservations; }

    public double getOverallAvgDelayMinutes() { return overallAvgDelayMinutes; }
    public void setOverallAvgDelayMinutes(double overallAvgDelayMinutes) { this.overallAvgDelayMinutes = overallAvgDelayMinutes; }

    public double getOverallOnTimePercentage() { return overallOnTimePercentage; }
    public void setOverallOnTimePercentage(double overallOnTimePercentage) { this.overallOnTimePercentage = overallOnTimePercentage; }

    public int getFrequentlyDelayedRouteCount() { return frequentlyDelayedRouteCount; }
    public void setFrequentlyDelayedRouteCount(int frequentlyDelayedRouteCount) { this.frequentlyDelayedRouteCount = frequentlyDelayedRouteCount; }

    public int getTotalFeedbackCount() { return totalFeedbackCount; }
    public void setTotalFeedbackCount(int totalFeedbackCount) { this.totalFeedbackCount = totalFeedbackCount; }

    public double getOverallFeedbackRating() { return overallFeedbackRating; }
    public void setOverallFeedbackRating(double overallFeedbackRating) { this.overallFeedbackRating = overallFeedbackRating; }

    public boolean isMeetsFiveDayRequirement() { return meetsFiveDayRequirement; }
    public void setMeetsFiveDayRequirement(boolean meetsFiveDayRequirement) { this.meetsFiveDayRequirement = meetsFiveDayRequirement; }

    public List<RoutePerformance> getRoutePerformances() { return routePerformances; }
    public void setRoutePerformances(List<RoutePerformance> routePerformances) { this.routePerformances = routePerformances; }

    public List<DailySummary> getDailySummaries() { return dailySummaries; }
    public void setDailySummaries(List<DailySummary> dailySummaries) { this.dailySummaries = dailySummaries; }

    public List<LocalDate> getComparisonDates() { return comparisonDates; }
    public void setComparisonDates(List<LocalDate> comparisonDates) { this.comparisonDates = comparisonDates; }

    public List<DailyComparisonRow> getComparisonRows() { return comparisonRows; }
    public void setComparisonRows(List<DailyComparisonRow> comparisonRows) { this.comparisonRows = comparisonRows; }
}

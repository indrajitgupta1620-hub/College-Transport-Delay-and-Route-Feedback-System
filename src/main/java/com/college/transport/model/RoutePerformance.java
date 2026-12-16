package com.college.transport.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class RoutePerformance {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private int routeId;
    private String routeCode;
    private String routeName;
    private String origin;
    private LocalTime scheduledArrivalTime;
    private int delayThresholdMinutes;

    private int observationCount;
    private double avgDelayMinutes;
    private int maxDelayMinutes;
    private int minDelayMinutes;
    private int onTimeCount;
    private int delayedCount;
    private int severeDelayCount;
    private double onTimePercentage;
    private double delayFrequencyPercentage;

    private int feedbackCount;
    private double avgFeedbackRating;
    private String topDelayReason;
    private String topFeedbackIssue;
    private String classification;
    private boolean frequentlyDelayed;
    private String recommendation;

    public int getRouteId() { return routeId; }
    public void setRouteId(int routeId) { this.routeId = routeId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public LocalTime getScheduledArrivalTime() { return scheduledArrivalTime; }
    public void setScheduledArrivalTime(LocalTime scheduledArrivalTime) { this.scheduledArrivalTime = scheduledArrivalTime; }

    public String getScheduledTimeFormatted() {
        return scheduledArrivalTime != null ? scheduledArrivalTime.format(TIME_FMT) : "-";
    }

    public String getAvgActualTimeFormatted() {
        if (scheduledArrivalTime == null || observationCount == 0) {
            return "-";
        }
        return scheduledArrivalTime.plusMinutes(Math.round(avgDelayMinutes)).format(TIME_FMT);
    }

    public int getDelayThresholdMinutes() { return delayThresholdMinutes; }
    public void setDelayThresholdMinutes(int delayThresholdMinutes) { this.delayThresholdMinutes = delayThresholdMinutes; }

    public int getObservationCount() { return observationCount; }
    public void setObservationCount(int observationCount) { this.observationCount = observationCount; }

    public double getAvgDelayMinutes() { return avgDelayMinutes; }
    public void setAvgDelayMinutes(double avgDelayMinutes) { this.avgDelayMinutes = avgDelayMinutes; }

    public int getMaxDelayMinutes() { return maxDelayMinutes; }
    public void setMaxDelayMinutes(int maxDelayMinutes) { this.maxDelayMinutes = maxDelayMinutes; }

    public int getMinDelayMinutes() { return minDelayMinutes; }
    public void setMinDelayMinutes(int minDelayMinutes) { this.minDelayMinutes = minDelayMinutes; }

    public int getOnTimeCount() { return onTimeCount; }
    public void setOnTimeCount(int onTimeCount) { this.onTimeCount = onTimeCount; }

    public int getDelayedCount() { return delayedCount; }
    public void setDelayedCount(int delayedCount) { this.delayedCount = delayedCount; }

    public int getSevereDelayCount() { return severeDelayCount; }
    public void setSevereDelayCount(int severeDelayCount) { this.severeDelayCount = severeDelayCount; }

    public double getOnTimePercentage() { return onTimePercentage; }
    public void setOnTimePercentage(double onTimePercentage) { this.onTimePercentage = onTimePercentage; }

    public double getDelayFrequencyPercentage() { return delayFrequencyPercentage; }
    public void setDelayFrequencyPercentage(double delayFrequencyPercentage) { this.delayFrequencyPercentage = delayFrequencyPercentage; }

    public int getFeedbackCount() { return feedbackCount; }
    public void setFeedbackCount(int feedbackCount) { this.feedbackCount = feedbackCount; }

    public double getAvgFeedbackRating() { return avgFeedbackRating; }
    public void setAvgFeedbackRating(double avgFeedbackRating) { this.avgFeedbackRating = avgFeedbackRating; }

    public String getTopDelayReason() { return topDelayReason; }
    public void setTopDelayReason(String topDelayReason) { this.topDelayReason = topDelayReason; }

    public String getTopFeedbackIssue() { return topFeedbackIssue; }
    public void setTopFeedbackIssue(String topFeedbackIssue) { this.topFeedbackIssue = topFeedbackIssue; }

    public String getClassification() { return classification; }
    public void setClassification(String classification) { this.classification = classification; }

    public boolean isFrequentlyDelayed() { return frequentlyDelayed; }
    public void setFrequentlyDelayed(boolean frequentlyDelayed) { this.frequentlyDelayed = frequentlyDelayed; }

    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
}

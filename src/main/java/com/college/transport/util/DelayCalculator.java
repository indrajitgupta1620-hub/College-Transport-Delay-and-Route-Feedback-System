package com.college.transport.util;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Pure domain utility for computing bus arrival delays and classifying route delay severity.
 */
public final class DelayCalculator {
    public static final int DEFAULT_THRESHOLD_MINUTES = 5;
    public static final int SEVERE_DELAY_MINUTES = 15;

    private DelayCalculator() {
    }

    /**
     * Computes signed delay in minutes (actual - scheduled).
     * Negative values indicate early arrival; zero indicates exact on-time arrival.
     */
    public static int calculateDelayMinutes(LocalTime scheduled, LocalTime actual) {
        if (scheduled == null || actual == null) {
            throw new IllegalArgumentException("Scheduled and actual arrival times are required.");
        }
        return (int) Duration.between(scheduled, actual).toMinutes();
    }

    /**
     * Classifies an individual arrival observation against the route's on-time threshold.
     */
    public static String classifyObservation(int delayMinutes, int thresholdMinutes) {
        int threshold = thresholdMinutes >= 0 ? thresholdMinutes : DEFAULT_THRESHOLD_MINUTES;
        if (delayMinutes < 0) {
            return "EARLY";
        }
        if (delayMinutes <= threshold) {
            return "ON_TIME";
        }
        if (delayMinutes < SEVERE_DELAY_MINUTES) {
            return "MINOR_DELAY";
        }
        return "SEVERE_DELAY";
    }

    /**
     * Classifies overall route reliability based on average delay and delay frequency percentage.
     */
    public static String classifyRoutePerformance(double avgDelayMinutes, double delayFrequencyPct, int observationCount) {
        if (observationCount == 0) {
            return "NO_DATA";
        }
        if (avgDelayMinutes >= 15.0 || (delayFrequencyPct >= 75.0 && avgDelayMinutes >= 12.0)) {
            return "CRITICAL";
        }
        if (avgDelayMinutes >= 8.0 || delayFrequencyPct >= 50.0) {
            return "FREQUENTLY_DELAYED";
        }
        if (avgDelayMinutes >= 4.0 || delayFrequencyPct >= 25.0) {
            return "MODERATE";
        }
        return "RELIABLE";
    }

    public static boolean isFrequentlyDelayedClassification(String classification) {
        return "CRITICAL".equals(classification) || "FREQUENTLY_DELAYED".equals(classification);
    }

    public static String buildRecommendation(String classification, String topReason, String topFeedbackIssue, double avgDelayMinutes) {
        if ("NO_DATA".equals(classification)) {
            return "Record at least 5 days of arrival observations to establish a performance baseline.";
        }
        if ("RELIABLE".equals(classification)) {
            return "Maintain current dispatch timing and monitor for weather-related disruptions.";
        }
        String cause = (topReason != null && !"None".equalsIgnoreCase(topReason) && !topReason.isBlank())
                ? topReason
                : (topFeedbackIssue != null && !topFeedbackIssue.isBlank() ? topFeedbackIssue : "recurring route congestion");

        if ("CRITICAL".equals(classification)) {
            int shiftMinutes = Math.max(10, (int) (Math.ceil(avgDelayMinutes / 5.0) * 5));
            return "Advance morning departure by " + shiftMinutes + " min and evaluate alternate corridor for " + cause + ".";
        }
        if ("FREQUENTLY_DELAYED".equals(classification)) {
            return "Adjust schedule buffer by 10 min and address " + cause + ".";
        }
        return "Monitor peak-hour delays linked to " + cause + ".";
    }
}

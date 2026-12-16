package com.college.transport.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class DailyComparisonRow {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private int routeId;
    private String routeCode;
    private String routeName;
    private LocalTime scheduledTime;
    private double avgDelayMinutes;
    private int daysObserved;
    private int daysDelayed;
    private Map<LocalDate, DelayObservation> observationsByDate = new LinkedHashMap<>();

    public int getRouteId() { return routeId; }
    public void setRouteId(int routeId) { this.routeId = routeId; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public LocalTime getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(LocalTime scheduledTime) { this.scheduledTime = scheduledTime; }

    public String getScheduledTimeFormatted() {
        return scheduledTime != null ? scheduledTime.format(TIME_FMT) : "-";
    }

    public double getAvgDelayMinutes() { return avgDelayMinutes; }
    public void setAvgDelayMinutes(double avgDelayMinutes) { this.avgDelayMinutes = avgDelayMinutes; }

    public int getDaysObserved() { return daysObserved; }
    public void setDaysObserved(int daysObserved) { this.daysObserved = daysObserved; }

    public int getDaysDelayed() { return daysDelayed; }
    public void setDaysDelayed(int daysDelayed) { this.daysDelayed = daysDelayed; }

    public Map<LocalDate, DelayObservation> getObservationsByDate() { return observationsByDate; }
    public void setObservationsByDate(Map<LocalDate, DelayObservation> observationsByDate) {
        this.observationsByDate = observationsByDate;
    }
}

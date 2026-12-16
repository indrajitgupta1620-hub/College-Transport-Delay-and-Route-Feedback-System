package com.college.transport.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Route {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private int id;
    private String routeCode;
    private String routeName;
    private String origin;
    private String destination;
    private LocalTime scheduledArrivalTime;
    private double distanceKm;
    private String stopsSummary;
    private int delayThresholdMinutes;
    private String status;

    public Route() {
        this.destination = "Main College Campus";
        this.delayThresholdMinutes = 5;
        this.status = "ACTIVE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRouteCode() { return routeCode; }
    public void setRouteCode(String routeCode) { this.routeCode = routeCode; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalTime getScheduledArrivalTime() { return scheduledArrivalTime; }
    public void setScheduledArrivalTime(LocalTime scheduledArrivalTime) { this.scheduledArrivalTime = scheduledArrivalTime; }

    public String getScheduledTimeFormatted() {
        return scheduledArrivalTime != null ? scheduledArrivalTime.format(TIME_FMT) : "";
    }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public String getStopsSummary() { return stopsSummary; }
    public void setStopsSummary(String stopsSummary) { this.stopsSummary = stopsSummary; }

    public int getDelayThresholdMinutes() { return delayThresholdMinutes; }
    public void setDelayThresholdMinutes(int delayThresholdMinutes) { this.delayThresholdMinutes = delayThresholdMinutes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

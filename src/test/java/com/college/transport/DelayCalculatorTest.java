package com.college.transport;

import com.college.transport.util.DelayCalculator;

import java.time.LocalTime;

public class DelayCalculatorTest {
    public static void main(String[] args) {
        testCalculateDelayMinutes();
        testClassifyObservation();
        testClassifyRoutePerformance();
        System.out.println("DelayCalculatorTest: all assertions passed.");
    }

    private static void testCalculateDelayMinutes() {
        assertEquals(-3, DelayCalculator.calculateDelayMinutes(LocalTime.of(8, 30), LocalTime.of(8, 27)), "early arrival");
        assertEquals(0, DelayCalculator.calculateDelayMinutes(LocalTime.of(8, 30), LocalTime.of(8, 30)), "exact arrival");
        assertEquals(18, DelayCalculator.calculateDelayMinutes(LocalTime.of(8, 30), LocalTime.of(8, 48)), "late arrival");

        boolean threw = false;
        try {
            DelayCalculator.calculateDelayMinutes(null, LocalTime.of(8, 30));
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assertTrue(threw, "null scheduled time should throw IllegalArgumentException");
    }

    private static void testClassifyObservation() {
        assertEquals("EARLY", DelayCalculator.classifyObservation(-2, 5), "negative delay");
        assertEquals("ON_TIME", DelayCalculator.classifyObservation(0, 5), "zero delay");
        assertEquals("ON_TIME", DelayCalculator.classifyObservation(5, 5), "at threshold");
        assertEquals("MINOR_DELAY", DelayCalculator.classifyObservation(6, 5), "above threshold");
        assertEquals("MINOR_DELAY", DelayCalculator.classifyObservation(14, 5), "just under severe");
        assertEquals("SEVERE_DELAY", DelayCalculator.classifyObservation(15, 5), "at severe threshold");
    }

    private static void testClassifyRoutePerformance() {
        assertEquals("NO_DATA", DelayCalculator.classifyRoutePerformance(0, 0, 0), "no observations");
        assertEquals("CRITICAL", DelayCalculator.classifyRoutePerformance(16.5, 100.0, 5), "critical avg delay");
        assertEquals("FREQUENTLY_DELAYED", DelayCalculator.classifyRoutePerformance(10.0, 80.0, 5), "frequently delayed");
        assertEquals("MODERATE", DelayCalculator.classifyRoutePerformance(4.5, 30.0, 5), "moderate delay");
        assertEquals("RELIABLE", DelayCalculator.classifyRoutePerformance(1.2, 10.0, 5), "reliable route");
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

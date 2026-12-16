<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>Weekly Transport Performance Report</h1>
        <p>Consolidated weekly summary of route punctuality, delay hotspots, student ratings, and corrective actions.</p>
    </div>
    <div class="actions-inline no-print">
        <a href="${pageContext.request.contextPath}/reports?startDate=${startDate}&endDate=${endDate}&format=csv"
           class="btn btn-secondary">Export CSV</a>
        <button type="button" class="btn btn-primary" onclick="window.print()">Print Report</button>
    </div>
</div>

<div class="card no-print">
    <form method="get" action="${pageContext.request.contextPath}/reports" class="filter-bar" style="margin-bottom:0;">
        <div class="form-group">
            <label for="repStart">Week Start Date</label>
            <input id="repStart" type="date" name="startDate" value="${startDate}">
        </div>
        <div class="form-group">
            <label for="repEnd">Week End Date</label>
            <input id="repEnd" type="date" name="endDate" value="${endDate}">
        </div>
        <button type="submit" class="btn btn-primary">Generate Report</button>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-secondary">Latest Week</a>
    </form>
</div>

<c:if test="${not empty report}">
    <div class="card">
        <div class="card-header">
            <h2>Executive Summary (${report.startDate} to ${report.endDate})</h2>
            <span class="badge ${report.meetsFiveDayRequirement ? 'badge-RELIABLE' : 'badge-MINOR_DELAY'}">
                ${report.observedDaysCount} Observation Days
            </span>
        </div>
        <div class="kpi-grid" style="margin-bottom:0;">
            <div class="kpi-card">
                <div class="kpi-label">Total Arrival Checks</div>
                <div class="kpi-value">${report.totalObservations}</div>
                <div class="kpi-sub">Across ${report.observedDaysCount} days</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Weekly Avg Delay</div>
                <div class="kpi-value">${report.overallAvgDelayMinutes} min</div>
                <div class="kpi-sub">Mean variance vs schedule</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Weekly On-Time Rate</div>
                <div class="kpi-value">${report.overallOnTimePercentage}%</div>
                <div class="kpi-sub">Arrivals within route tolerance</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Flagged Delayed Routes</div>
                <div class="kpi-value">${report.frequentlyDelayedRouteCount}</div>
                <div class="kpi-sub">Require schedule or route action</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">Avg Student Rating</div>
                <div class="kpi-value">${report.overallFeedbackRating} / 5</div>
                <div class="kpi-sub">${report.totalFeedbackCount} feedback entries</div>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Route Performance Breakdown &amp; Recommendations</h2>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Route</th>
                    <th>Sched / Avg Actual</th>
                    <th>Obs</th>
                    <th>Avg Delay</th>
                    <th>Min / Max</th>
                    <th>On-Time %</th>
                    <th>Delay Freq</th>
                    <th>Status</th>
                    <th>Top Cause &amp; Feedback</th>
                    <th>Action Plan</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="rp" items="${report.routePerformances}">
                    <tr>
                        <td>
                            <strong><c:out value="${rp.routeCode}"/></strong>
                            <div style="font-size:0.8rem;color:#475569;"><c:out value="${rp.routeName}"/></div>
                        </td>
                        <td>${rp.scheduledTimeFormatted} &rarr; <strong>${rp.avgActualTimeFormatted}</strong></td>
                        <td>${rp.observationCount}</td>
                        <td>
                            <strong>
                                <c:choose>
                                    <c:when test="${rp.avgDelayMinutes > 0}">+${rp.avgDelayMinutes}m</c:when>
                                    <c:otherwise>${rp.avgDelayMinutes}m</c:otherwise>
                                </c:choose>
                            </strong>
                        </td>
                        <td>${rp.minDelayMinutes}m / ${rp.maxDelayMinutes}m</td>
                        <td>${rp.onTimePercentage}%</td>
                        <td>${rp.delayFrequencyPercentage}%</td>
                        <td><span class="badge badge-${rp.classification}"><c:out value="${rp.classification}"/></span></td>
                        <td>
                            <div>Obs: <c:out value="${rp.topDelayReason}"/></div>
                            <div style="font-size:0.78rem;color:#475569;">Student: <c:out value="${rp.topFeedbackIssue}"/></div>
                        </td>
                        <td style="max-width:240px;"><c:out value="${rp.recommendation}"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Daily Transport Performance Trend</h2>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Date</th>
                    <th>Total Trips</th>
                    <th>Delayed Trips</th>
                    <th>On-Time %</th>
                    <th>Avg Delay (min)</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="ds" items="${report.dailySummaries}">
                    <tr>
                        <td><strong>${ds.date}</strong></td>
                        <td>${ds.observationCount}</td>
                        <td>${ds.delayedCount}</td>
                        <td>${ds.onTimePercentage}%</td>
                        <td>+${ds.avgDelayMinutes} min</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty report.dailySummaries}">
                    <tr><td colspan="5">No observations recorded for this period.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/footer.jspf" %>

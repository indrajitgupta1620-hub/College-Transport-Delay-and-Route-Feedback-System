<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>5+ Day Scheduled vs. Actual Timing Comparison</h1>
        <p>Side-by-side comparison of scheduled arrival times against multi-day observed arrival timings.</p>
    </div>
    <a href="${pageContext.request.contextPath}/observations" class="btn btn-primary">+ Add Observation</a>
</div>

<div class="card">
    <form method="get" action="${pageContext.request.contextPath}/comparison" class="filter-bar">
        <div class="form-group">
            <label for="cmpStart">From Date</label>
            <input id="cmpStart" type="date" name="startDate" value="${startDate}">
        </div>
        <div class="form-group">
            <label for="cmpEnd">To Date</label>
            <input id="cmpEnd" type="date" name="endDate" value="${endDate}">
        </div>
        <button type="submit" class="btn btn-primary">Compare Window</button>
        <a href="${pageContext.request.contextPath}/comparison" class="btn btn-secondary">Latest 7 Days</a>
    </form>

    <c:if test="${not empty report}">
        <c:choose>
            <c:when test="${report.meetsFiveDayRequirement}">
                <div class="alert alert-success" style="margin-bottom:0;">
                    <strong>5-Day Observation Requirement Met:</strong>
                    Comparing <strong>${report.observedDaysCount}</strong> observation days
                    (${report.startDate} to ${report.endDate}) across <strong>${report.totalObservations}</strong> arrival checks.
                </div>
            </c:when>
            <c:otherwise>
                <div class="alert alert-warning" style="margin-bottom:0;">
                    <strong>Fewer Than 5 Observation Days Selected:</strong>
                    Currently showing <strong>${report.observedDaysCount}</strong> day(s). Expand the date range or record more daily observations to satisfy the 5-day minimum.
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>
</div>

<c:if test="${not empty report}">
    <div class="card">
        <div class="card-header">
            <h2>Route-by-Route Multi-Day Arrival Matrix</h2>
            <span style="font-size:0.84rem;color:#475569;">Green: on time/early &bull; Amber: minor delay (&le;14m) &bull; Red: severe delay (&ge;15m)</span>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Route</th>
                    <th>Scheduled</th>
                    <c:forEach var="d" items="${report.comparisonDates}">
                        <th class="matrix-cell">${d}</th>
                    </c:forEach>
                    <th class="matrix-cell">Avg Delay</th>
                    <th class="matrix-cell">Days Delayed</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="row" items="${report.comparisonRows}">
                    <tr>
                        <td>
                            <strong><c:out value="${row.routeCode}"/></strong>
                            <div style="font-size:0.8rem;color:#475569;"><c:out value="${row.routeName}"/></div>
                        </td>
                        <td><strong>${row.scheduledTimeFormatted}</strong></td>
                        <c:forEach var="d" items="${report.comparisonDates}">
                            <c:set var="cell" value="${row.observationsByDate[d]}"/>
                            <td class="matrix-cell">
                                <c:choose>
                                    <c:when test="${not empty cell}">
                                        <span class="matrix-time">${cell.actualTimeFormatted}</span>
                                        <span class="matrix-diff ${cell.delayMinutes >= 15 ? 'diff-late' : (cell.delayMinutes > 5 ? 'diff-minor' : 'diff-ok')}">
                                            <c:choose>
                                                <c:when test="${cell.delayMinutes > 0}">+${cell.delayMinutes} min</c:when>
                                                <c:when test="${cell.delayMinutes == 0}">0 min</c:when>
                                                <c:otherwise>${cell.delayMinutes} min</c:otherwise>
                                            </c:choose>
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color:#94a3b8;">&mdash;</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </c:forEach>
                        <td class="matrix-cell">
                            <strong>
                                <c:choose>
                                    <c:when test="${row.avgDelayMinutes > 0}">+${row.avgDelayMinutes} min</c:when>
                                    <c:otherwise>${row.avgDelayMinutes} min</c:otherwise>
                                </c:choose>
                            </strong>
                        </td>
                        <td class="matrix-cell">${row.daysDelayed} / ${row.daysObserved}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Day-by-Day Delay Trend</h2>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Observation Date</th>
                    <th>Routes Observed</th>
                    <th>Delayed Arrivals</th>
                    <th>On-Time %</th>
                    <th>Daily Avg Delay</th>
                    <th style="min-width:180px;">Avg Delay Visual</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="ds" items="${report.dailySummaries}">
                    <tr>
                        <td><strong>${ds.date}</strong></td>
                        <td>${ds.observationCount}</td>
                        <td>${ds.delayedCount}</td>
                        <td>${ds.onTimePercentage}%</td>
                        <td><strong>+${ds.avgDelayMinutes} min</strong></td>
                        <td>
                            <c:set var="barWidth" value="${ds.avgDelayMinutes * 4 > 100 ? 100 : (ds.avgDelayMinutes < 0 ? 0 : ds.avgDelayMinutes * 4)}"/>
                            <div class="bar-track">
                                <div class="bar-fill ${ds.avgDelayMinutes >= 12 ? 'bar-danger' : (ds.avgDelayMinutes >= 6 ? 'bar-warning' : 'bar-success')}"
                                     style="width: ${barWidth}%;"></div>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty report.dailySummaries}">
                    <tr><td colspan="6">No observations found in this date range.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/footer.jspf" %>

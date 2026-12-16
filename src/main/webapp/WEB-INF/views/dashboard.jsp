<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>Transport Operations Dashboard</h1>
        <p>Monitor bus arrival delays, route reliability, and student-reported transport issues.</p>
    </div>
    <div class="actions-inline">
        <a href="${pageContext.request.contextPath}/observations" class="btn btn-primary">+ Record Arrival</a>
        <a href="${pageContext.request.contextPath}/comparison" class="btn btn-secondary">5-Day Comparison</a>
        <a href="${pageContext.request.contextPath}/reports" class="btn btn-secondary">Weekly Report</a>
    </div>
</div>

<c:if test="${not empty report}">
    <c:choose>
        <c:when test="${report.meetsFiveDayRequirement}">
            <div class="alert alert-info">
                <strong>Multi-Day Observation Coverage Verified:</strong>
                Collected <strong>${report.totalObservations}</strong> arrival observations across
                <strong>${report.observedDaysCount}</strong> distinct days (meets the 5+ day comparison requirement).
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-warning">
                <strong>Observation Coverage Notice:</strong>
                Currently <strong>${report.observedDaysCount}</strong> observation day(s) recorded. Record at least 5 days of arrivals for full trend comparison.
            </div>
        </c:otherwise>
    </c:choose>

    <div class="kpi-grid">
        <div class="kpi-card">
            <div class="kpi-label">Active Routes &amp; Fleet</div>
            <div class="kpi-value">${routeCount} / ${busCount}</div>
            <div class="kpi-sub">Routes tracked / registered buses</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Overall Avg Delay</div>
            <div class="kpi-value">${report.overallAvgDelayMinutes} min</div>
            <div class="kpi-sub">Across ${report.totalObservations} recorded arrivals</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">On-Time Arrival Rate</div>
            <div class="kpi-value">${report.overallOnTimePercentage}%</div>
            <div class="kpi-sub">Within each route's tolerance window</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Frequently Delayed Routes</div>
            <div class="kpi-value" style="color: ${report.frequentlyDelayedRouteCount > 0 ? '#b91c1c' : '#15803d'};">
                ${report.frequentlyDelayedRouteCount}
            </div>
            <div class="kpi-sub">Routes flagged CRITICAL or FREQUENTLY DELAYED</div>
        </div>
        <div class="kpi-card">
            <div class="kpi-label">Student Feedback</div>
            <div class="kpi-value">${report.overallFeedbackRating} / 5</div>
            <div class="kpi-sub">${report.totalFeedbackCount} student submissions</div>
        </div>
    </div>

    <c:if test="${not empty delayedRoutes}">
        <div class="card">
            <div class="card-header">
                <h2>Frequently Delayed Routes &amp; Root-Cause Insights</h2>
                <span class="badge badge-CRITICAL">${delayedRoutes.size()} Action Needed</span>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Route</th>
                        <th>Scheduled &rarr; Avg Actual</th>
                        <th>Avg Delay</th>
                        <th>Delay Freq</th>
                        <th>Status</th>
                        <th>Primary Cause &amp; Student Issue</th>
                        <th>Recommended Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="rp" items="${delayedRoutes}">
                        <tr>
                            <td>
                                <strong><c:out value="${rp.routeCode}"/></strong> - <c:out value="${rp.routeName}"/>
                            </td>
                            <td>${rp.scheduledTimeFormatted} &rarr; <strong>${rp.avgActualTimeFormatted}</strong></td>
                            <td><strong>+${rp.avgDelayMinutes} min</strong> (max ${rp.maxDelayMinutes}m)</td>
                            <td>${rp.delayFrequencyPercentage}% (${rp.delayedCount}/${rp.observationCount})</td>
                            <td><span class="badge badge-${rp.classification}"><c:out value="${rp.classification}"/></span></td>
                            <td>
                                <div>Obs: <strong><c:out value="${rp.topDelayReason}"/></strong></div>
                                <div style="font-size:0.8rem;color:#475569;">Feedback: <c:out value="${rp.topFeedbackIssue}"/></div>
                            </td>
                            <td><c:out value="${rp.recommendation}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </c:if>

    <div class="card">
        <div class="card-header">
            <h2>Average Delay &amp; Reliability by Route</h2>
            <a href="${pageContext.request.contextPath}/comparison" class="btn btn-sm btn-secondary">View Day-by-Day Matrix</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Route</th>
                    <th>Scheduled</th>
                    <th>Avg Actual</th>
                    <th>Obs</th>
                    <th>Avg Delay</th>
                    <th>On-Time %</th>
                    <th style="min-width:130px;">Reliability Bar</th>
                    <th>Rating</th>
                    <th>Classification</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="rp" items="${report.routePerformances}">
                    <tr>
                        <td><strong><c:out value="${rp.routeCode}"/></strong> &mdash; <c:out value="${rp.routeName}"/></td>
                        <td>${rp.scheduledTimeFormatted}</td>
                        <td>${rp.avgActualTimeFormatted}</td>
                        <td>${rp.observationCount}</td>
                        <td>
                            <strong>
                                <c:choose>
                                    <c:when test="${rp.avgDelayMinutes > 0}">+${rp.avgDelayMinutes} min</c:when>
                                    <c:otherwise>${rp.avgDelayMinutes} min</c:otherwise>
                                </c:choose>
                            </strong>
                        </td>
                        <td>${rp.onTimePercentage}%</td>
                        <td>
                            <div class="bar-track">
                                <div class="bar-fill ${rp.onTimePercentage >= 75 ? 'bar-success' : (rp.onTimePercentage >= 45 ? 'bar-warning' : 'bar-danger')}"
                                     style="width: ${rp.onTimePercentage}%;"></div>
                            </div>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${rp.feedbackCount > 0}">${rp.avgFeedbackRating} / 5 (${rp.feedbackCount})</c:when>
                                <c:otherwise>-</c:otherwise>
                            </c:choose>
                        </td>
                        <td><span class="badge badge-${rp.classification}"><c:out value="${rp.classification}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <h2>Recent Arrival Observations</h2>
            <a href="${pageContext.request.contextPath}/observations" class="btn btn-sm btn-secondary">All Observations</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Date</th>
                    <th>Route / Bus</th>
                    <th>Sched &rarr; Actual</th>
                    <th>Variance</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="obs" items="${recentObservations}">
                    <tr>
                        <td>${obs.observationDate}</td>
                        <td>
                            <strong><c:out value="${obs.routeCode}"/></strong>
                            <span style="color:#64748b;">(<c:out value="${obs.busNumber}"/>)</span>
                        </td>
                        <td>${obs.scheduledTimeFormatted} &rarr; ${obs.actualTimeFormatted}</td>
                        <td>
                            <span class="badge badge-${obs.delayStatus}">
                                <c:choose>
                                    <c:when test="${obs.delayMinutes > 0}">+${obs.delayMinutes}m</c:when>
                                    <c:otherwise>${obs.delayMinutes}m</c:otherwise>
                                </c:choose>
                            </span>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty recentObservations}">
                    <tr><td colspan="4">No observations recorded yet.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Recent Student Feedback</h2>
            <a href="${pageContext.request.contextPath}/feedback" class="btn btn-sm btn-secondary">Submit / View All</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Route</th>
                    <th>Issue</th>
                    <th>Rating</th>
                    <th>Comment</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="fb" items="${recentFeedbacks}">
                    <tr>
                        <td><strong><c:out value="${fb.routeCode}"/></strong></td>
                        <td><c:out value="${fb.issueCategory}"/></td>
                        <td>${fb.rating} / 5</td>
                        <td><c:out value="${fb.comments}"/></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty recentFeedbacks}">
                    <tr><td colspan="4">No student feedback submitted yet.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jspf" %>

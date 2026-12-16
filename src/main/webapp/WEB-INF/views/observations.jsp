<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>Daily Arrival &amp; Delay Observations</h1>
        <p>Record scheduled and actual arrival times daily to measure variance and isolate route bottlenecks.</p>
    </div>
    <a href="${pageContext.request.contextPath}/comparison" class="btn btn-secondary">View 5+ Day Timing Matrix</a>
</div>

<div class="card">
    <div class="card-header">
        <h2>Record New Arrival Observation</h2>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/observations" class="form-grid">
        <input type="hidden" name="action" value="create">
        <div class="form-group">
            <label for="observationDate">Observation Date *</label>
            <input id="observationDate" type="date" name="observationDate" required value="${today}">
        </div>
        <div class="form-group">
            <label for="obsRouteId">Route *</label>
            <select id="obsRouteId" name="routeId" required onchange="syncScheduledTime()">
                <option value="">-- Select Route --</option>
                <c:forEach var="r" items="${routes}">
                    <option value="${r.id}" data-scheduled="${r.scheduledTimeFormatted}">
                        <c:out value="${r.routeCode}"/> - <c:out value="${r.routeName}"/> (${r.scheduledTimeFormatted})
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="obsBusId">Bus *</label>
            <select id="obsBusId" name="busId" required>
                <option value="">-- Select Bus --</option>
                <c:forEach var="b" items="${buses}">
                    <option value="${b.id}">
                        <c:out value="${b.busNumber}"/> (<c:out value="${b.driverName}"/>)
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="obsScheduledTime">Scheduled Arrival *</label>
            <input id="obsScheduledTime" type="time" name="scheduledTime" required value="08:30">
        </div>
        <div class="form-group">
            <label for="obsActualTime">Actual Arrival *</label>
            <input id="obsActualTime" type="time" name="actualTime" required value="08:40">
        </div>
        <div class="form-group">
            <label for="trafficLevel">Traffic Level</label>
            <select id="trafficLevel" name="trafficLevel">
                <option value="LOW">LOW</option>
                <option value="MODERATE" selected>MODERATE</option>
                <option value="HIGH">HIGH</option>
                <option value="SEVERE">SEVERE</option>
            </select>
        </div>
        <div class="form-group">
            <label for="weatherCondition">Weather</label>
            <select id="weatherCondition" name="weatherCondition">
                <option value="Clear">Clear</option>
                <option value="Light Rain">Light Rain</option>
                <option value="Heavy Rain">Heavy Rain</option>
                <option value="Foggy">Foggy</option>
            </select>
        </div>
        <div class="form-group">
            <label for="delayReason">Observed Delay Reason</label>
            <select id="delayReason" name="delayReason">
                <option value="None">None (On-Time)</option>
                <option value="Highway Construction">Highway Construction</option>
                <option value="Signal Congestion">Signal Congestion</option>
                <option value="Railway Crossing">Railway Crossing</option>
                <option value="Market Bottleneck">Market Bottleneck</option>
                <option value="Overcrowding Boarding">Overcrowding Boarding</option>
                <option value="Late Depot Dispatch">Late Depot Dispatch</option>
                <option value="Weather Slowdown">Weather Slowdown</option>
                <option value="Mechanical Issue">Mechanical Issue</option>
            </select>
        </div>
        <div class="form-group">
            <label for="recordedBy">Recorded By</label>
            <input id="recordedBy" type="text" name="recordedBy" value="Transport Coordinator">
        </div>
        <div class="form-group full">
            <label for="remarks">Field Remarks</label>
            <input id="remarks" type="text" name="remarks" placeholder="e.g. Bottleneck near Flyover Junction">
        </div>
        <div class="form-group full">
            <button type="submit" class="btn btn-primary">Save Observation</button>
        </div>
    </form>
</div>

<div class="card">
    <div class="card-header">
        <h2>Recorded Arrival Log (${observations.size()})</h2>
    </div>
    <form method="get" action="${pageContext.request.contextPath}/observations" class="filter-bar">
        <div class="form-group">
            <label for="filterRoute">Route</label>
            <select id="filterRoute" name="routeId">
                <option value="">All Routes</option>
                <c:forEach var="r" items="${routes}">
                    <option value="${r.id}" ${selectedRouteId == r.id ? 'selected' : ''}>
                        <c:out value="${r.routeCode}"/> - <c:out value="${r.routeName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="filterStart">From Date</label>
            <input id="filterStart" type="date" name="startDate" value="${startDate}">
        </div>
        <div class="form-group">
            <label for="filterEnd">To Date</label>
            <input id="filterEnd" type="date" name="endDate" value="${endDate}">
        </div>
        <button type="submit" class="btn btn-primary">Filter</button>
        <a href="${pageContext.request.contextPath}/observations" class="btn btn-secondary">Reset</a>
    </form>

    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Date</th>
                <th>Route</th>
                <th>Bus</th>
                <th>Scheduled</th>
                <th>Actual</th>
                <th>Delay</th>
                <th>Status</th>
                <th>Traffic / Weather</th>
                <th>Reason &amp; Remarks</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="o" items="${observations}">
                <tr>
                    <td>${o.observationDate}</td>
                    <td><strong><c:out value="${o.routeCode}"/></strong> - <c:out value="${o.routeName}"/></td>
                    <td><c:out value="${o.busNumber}"/></td>
                    <td>${o.scheduledTimeFormatted}</td>
                    <td><strong>${o.actualTimeFormatted}</strong></td>
                    <td>
                        <c:choose>
                            <c:when test="${o.delayMinutes > 0}">+${o.delayMinutes} min</c:when>
                            <c:otherwise>${o.delayMinutes} min</c:otherwise>
                        </c:choose>
                    </td>
                    <td><span class="badge badge-${o.delayStatus}"><c:out value="${o.delayStatus}"/></span></td>
                    <td>
                        <span class="badge badge-${o.trafficLevel}"><c:out value="${o.trafficLevel}"/></span>
                        <div style="font-size:0.78rem;color:#475569;"><c:out value="${o.weatherCondition}"/></div>
                    </td>
                    <td>
                        <strong><c:out value="${o.delayReason}"/></strong>
                        <c:if test="${not empty o.remarks}">
                            <div style="font-size:0.8rem;color:#475569;"><c:out value="${o.remarks}"/></div>
                        </c:if>
                    </td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/observations" style="margin:0;">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${o.id}">
                            <button type="submit" class="btn btn-sm btn-danger"
                                    onclick="return confirm('Delete this observation?');">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty observations}">
                <tr><td colspan="10">No matching observations found.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<script>
function syncScheduledTime() {
    var sel = document.getElementById('obsRouteId');
    var opt = sel.options[sel.selectedIndex];
    if (opt && opt.dataset.scheduled) {
        document.getElementById('obsScheduledTime').value = opt.dataset.scheduled;
    }
}
</script>

<%@ include file="/WEB-INF/views/footer.jspf" %>

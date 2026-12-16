<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>Student Route Feedback &amp; Problem Reports</h1>
        <p>Students can submit route-specific issues, delay experiences, and service ratings.</p>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <h2>Submit Student Route Feedback</h2>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/feedback" class="form-grid">
            <input type="hidden" name="action" value="create">
            <div class="form-group">
                <label for="studentName">Student Name *</label>
                <input id="studentName" type="text" name="studentName" required placeholder="Full name">
            </div>
            <div class="form-group">
                <label for="studentRollNo">Roll / Register No *</label>
                <input id="studentRollNo" type="text" name="studentRollNo" required placeholder="e.g. 23CS104">
            </div>
            <div class="form-group">
                <label for="fbRouteId">Route *</label>
                <select id="fbRouteId" name="routeId" required>
                    <option value="">-- Select Route --</option>
                    <c:forEach var="r" items="${routes}">
                        <option value="${r.id}">
                            <c:out value="${r.routeCode}"/> - <c:out value="${r.routeName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="fbBusId">Bus (Optional)</label>
                <select id="fbBusId" name="busId">
                    <option value="">-- Any / Unknown --</option>
                    <c:forEach var="b" items="${buses}">
                        <option value="${b.id}"><c:out value="${b.busNumber}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="travelDate">Travel Date *</label>
                <input id="travelDate" type="date" name="travelDate" required value="${today}">
            </div>
            <div class="form-group">
                <label for="rating">Service Rating (1-5) *</label>
                <select id="rating" name="rating">
                    <option value="5">5 - Excellent / Punctual</option>
                    <option value="4">4 - Good</option>
                    <option value="3" selected>3 - Average / Minor Delay</option>
                    <option value="2">2 - Poor / Frequent Delay</option>
                    <option value="1">1 - Critical Problem</option>
                </select>
            </div>
            <div class="form-group full">
                <label for="issueCategory">Issue Category *</label>
                <select id="issueCategory" name="issueCategory">
                    <option value="Traffic Congestion">Traffic Congestion</option>
                    <option value="Route Bottleneck">Route Bottleneck</option>
                    <option value="Overcrowding">Overcrowding</option>
                    <option value="Late Departure">Late Departure</option>
                    <option value="Missed First Lecture">Missed First Lecture</option>
                    <option value="Weather Delay">Weather Delay</option>
                    <option value="Vehicle Maintenance">Vehicle Maintenance</option>
                    <option value="Punctual Service">Punctual Service (Positive)</option>
                </select>
            </div>
            <div class="form-group full">
                <label for="comments">Detailed Feedback / Suggestions *</label>
                <textarea id="comments" name="comments" rows="3" required
                          placeholder="Describe the stop, delay impact, or suggested route adjustment..."></textarea>
            </div>
            <div class="form-group full">
                <button type="submit" class="btn btn-primary">Submit Feedback</button>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>Reported Issue Summary</h2>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Issue Category</th>
                    <th>Reports</th>
                    <th style="min-width:140px;">Share</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="entry" items="${issueBreakdown}">
                    <tr>
                        <td><strong><c:out value="${entry.key}"/></strong></td>
                        <td>${entry.value}</td>
                        <td>
                            <c:set var="pct" value="${feedbacks.size() > 0 ? (entry.value * 100 / feedbacks.size()) : 0}"/>
                            <div class="bar-track">
                                <div class="bar-fill ${entry.key == 'Punctual Service' ? 'bar-success' : 'bar-warning'}"
                                     style="width: ${pct}%;"></div>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty issueBreakdown}">
                    <tr><td colspan="3">No feedback entries for the current filter.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>Student Feedback Log (${feedbacks.size()})</h2>
    </div>
    <form method="get" action="${pageContext.request.contextPath}/feedback" class="filter-bar">
        <div class="form-group">
            <label for="fbFilterRoute">Route</label>
            <select id="fbFilterRoute" name="routeId">
                <option value="">All Routes</option>
                <c:forEach var="r" items="${routes}">
                    <option value="${r.id}" ${selectedRouteId == r.id ? 'selected' : ''}>
                        <c:out value="${r.routeCode}"/> - <c:out value="${r.routeName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="fbFilterIssue">Issue Category</label>
            <select id="fbFilterIssue" name="issueCategory">
                <option value="">All Categories</option>
                <option value="Traffic Congestion" ${selectedIssue == 'Traffic Congestion' ? 'selected' : ''}>Traffic Congestion</option>
                <option value="Route Bottleneck" ${selectedIssue == 'Route Bottleneck' ? 'selected' : ''}>Route Bottleneck</option>
                <option value="Overcrowding" ${selectedIssue == 'Overcrowding' ? 'selected' : ''}>Overcrowding</option>
                <option value="Late Departure" ${selectedIssue == 'Late Departure' ? 'selected' : ''}>Late Departure</option>
                <option value="Missed First Lecture" ${selectedIssue == 'Missed First Lecture' ? 'selected' : ''}>Missed First Lecture</option>
                <option value="Weather Delay" ${selectedIssue == 'Weather Delay' ? 'selected' : ''}>Weather Delay</option>
                <option value="Punctual Service" ${selectedIssue == 'Punctual Service' ? 'selected' : ''}>Punctual Service</option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Filter</button>
        <a href="${pageContext.request.contextPath}/feedback" class="btn btn-secondary">Reset</a>
    </form>

    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Date</th>
                <th>Student</th>
                <th>Route / Bus</th>
                <th>Issue</th>
                <th>Rating</th>
                <th>Comments</th>
                <th>Action</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="fb" items="${feedbacks}">
                <tr>
                    <td>${fb.travelDate}</td>
                    <td>
                        <strong><c:out value="${fb.studentName}"/></strong>
                        <div style="font-size:0.78rem;color:#475569;"><c:out value="${fb.studentRollNo}"/></div>
                    </td>
                    <td>
                        <strong><c:out value="${fb.routeCode}"/></strong>
                        <c:if test="${not empty fb.busNumber}">(<c:out value="${fb.busNumber}"/>)</c:if>
                    </td>
                    <td><span class="badge badge-${fb.issueCategory == 'Punctual Service' ? 'ON_TIME' : 'MINOR_DELAY'}"><c:out value="${fb.issueCategory}"/></span></td>
                    <td><strong>${fb.rating} / 5</strong></td>
                    <td style="max-width:340px;"><c:out value="${fb.comments}"/></td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/feedback" style="margin:0;">
                            <input type="hidden" name="action" value="delete">
                            <input type="hidden" name="id" value="${fb.id}">
                            <button type="submit" class="btn btn-sm btn-danger"
                                    onclick="return confirm('Remove this feedback entry?');">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty feedbacks}">
                <tr><td colspan="7">No student feedback matches your filters.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jspf" %>

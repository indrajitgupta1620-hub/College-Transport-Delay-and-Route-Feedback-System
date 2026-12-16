<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/header.jspf" %>

<div class="page-header">
    <div>
        <h1>Bus Fleet &amp; Route Management</h1>
        <p>Maintain college bus routes, scheduled arrival timings, delay thresholds, and vehicle assignments.</p>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-header">
            <h2>${not empty editRoute ? 'Edit Route' : 'Add New Route'}</h2>
            <c:if test="${not empty editRoute}">
                <a href="${pageContext.request.contextPath}/routes" class="btn btn-sm btn-secondary">Cancel Edit</a>
            </c:if>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/routes" class="form-grid">
            <input type="hidden" name="action" value="${not empty editRoute ? 'update' : 'create'}">
            <c:if test="${not empty editRoute}">
                <input type="hidden" name="id" value="${editRoute.id}">
            </c:if>
            <div class="form-group">
                <label for="routeCode">Route Code *</label>
                <input id="routeCode" type="text" name="routeCode" required placeholder="e.g. R-106"
                       value="<c:out value='${editRoute.routeCode}'/>">
            </div>
            <div class="form-group">
                <label for="routeName">Route Name *</label>
                <input id="routeName" type="text" name="routeName" required placeholder="e.g. West Gate Shuttle"
                       value="<c:out value='${editRoute.routeName}'/>">
            </div>
            <div class="form-group">
                <label for="origin">Origin *</label>
                <input id="origin" type="text" name="origin" required placeholder="Starting terminal"
                       value="<c:out value='${editRoute.origin}'/>">
            </div>
            <div class="form-group">
                <label for="destination">Destination</label>
                <input id="destination" type="text" name="destination"
                       value="<c:out value='${not empty editRoute ? editRoute.destination : "Main College Campus"}'/>">
            </div>
            <div class="form-group">
                <label for="scheduledArrivalTime">Scheduled Arrival *</label>
                <input id="scheduledArrivalTime" type="time" name="scheduledArrivalTime" required
                       value="${not empty editRoute ? editRoute.scheduledTimeFormatted : '08:30'}">
            </div>
            <div class="form-group">
                <label for="distanceKm">Distance (km)</label>
                <input id="distanceKm" type="number" step="0.1" min="0" name="distanceKm"
                       value="${not empty editRoute ? editRoute.distanceKm : '15.0'}">
            </div>
            <div class="form-group">
                <label for="delayThresholdMinutes">On-Time Tolerance (min)</label>
                <input id="delayThresholdMinutes" type="number" min="0" max="30" name="delayThresholdMinutes"
                       value="${not empty editRoute ? editRoute.delayThresholdMinutes : 5}">
            </div>
            <div class="form-group">
                <label for="routeStatus">Status</label>
                <select id="routeStatus" name="status">
                    <option value="ACTIVE" ${editRoute.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                    <option value="INACTIVE" ${editRoute.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                </select>
            </div>
            <div class="form-group full">
                <label for="stopsSummary">Key Stops</label>
                <input id="stopsSummary" type="text" name="stopsSummary" placeholder="Stop A -> Stop B -> Campus Gate"
                       value="<c:out value='${editRoute.stopsSummary}'/>">
            </div>
            <div class="form-group full">
                <button type="submit" class="btn btn-primary">${not empty editRoute ? 'Update Route' : 'Save Route'}</button>
            </div>
        </form>
    </div>

    <div class="card">
        <div class="card-header">
            <h2>${not empty editBus ? 'Edit Bus' : 'Register New Bus'}</h2>
            <c:if test="${not empty editBus}">
                <a href="${pageContext.request.contextPath}/routes" class="btn btn-sm btn-secondary">Cancel Edit</a>
            </c:if>
        </div>
        <form method="post" action="${pageContext.request.contextPath}/buses" class="form-grid">
            <input type="hidden" name="action" value="${not empty editBus ? 'update' : 'create'}">
            <c:if test="${not empty editBus}">
                <input type="hidden" name="id" value="${editBus.id}">
            </c:if>
            <div class="form-group">
                <label for="busNumber">Bus Number *</label>
                <input id="busNumber" type="text" name="busNumber" required placeholder="e.g. CB-07"
                       value="<c:out value='${editBus.busNumber}'/>">
            </div>
            <div class="form-group">
                <label for="registrationNo">Registration No *</label>
                <input id="registrationNo" type="text" name="registrationNo" required placeholder="e.g. KA-01-F-4107"
                       value="<c:out value='${editBus.registrationNo}'/>">
            </div>
            <div class="form-group">
                <label for="capacity">Seating Capacity</label>
                <input id="capacity" type="number" min="10" max="100" name="capacity"
                       value="${not empty editBus ? editBus.capacity : 50}">
            </div>
            <div class="form-group">
                <label for="busRouteId">Assigned Route</label>
                <select id="busRouteId" name="routeId">
                    <option value="">-- Unassigned --</option>
                    <c:forEach var="r" items="${routes}">
                        <option value="${r.id}" ${editBus.routeId == r.id ? 'selected' : ''}>
                            <c:out value="${r.routeCode}"/> - <c:out value="${r.routeName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="driverName">Driver Name *</label>
                <input id="driverName" type="text" name="driverName" required placeholder="Driver full name"
                       value="<c:out value='${editBus.driverName}'/>">
            </div>
            <div class="form-group">
                <label for="driverPhone">Driver Phone</label>
                <input id="driverPhone" type="text" name="driverPhone" placeholder="Phone number"
                       value="<c:out value='${editBus.driverPhone}'/>">
            </div>
            <div class="form-group">
                <label for="busStatus">Bus Status</label>
                <select id="busStatus" name="status">
                    <option value="ACTIVE" ${editBus.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                    <option value="MAINTENANCE" ${editBus.status == 'MAINTENANCE' ? 'selected' : ''}>MAINTENANCE</option>
                    <option value="INACTIVE" ${editBus.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                </select>
            </div>
            <div class="form-group full">
                <button type="submit" class="btn btn-primary">${not empty editBus ? 'Update Bus' : 'Register Bus'}</button>
            </div>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>Configured College Routes (${routes.size()})</h2>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Code</th>
                <th>Route Name</th>
                <th>Origin &rarr; Destination</th>
                <th>Scheduled Arrival</th>
                <th>Distance</th>
                <th>Tolerance</th>
                <th>Stops</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${routes}">
                <tr>
                    <td><strong><c:out value="${r.routeCode}"/></strong></td>
                    <td><c:out value="${r.routeName}"/></td>
                    <td><c:out value="${r.origin}"/> &rarr; <c:out value="${r.destination}"/></td>
                    <td><strong>${r.scheduledTimeFormatted}</strong></td>
                    <td>${r.distanceKm} km</td>
                    <td>&plusmn;${r.delayThresholdMinutes} min</td>
                    <td style="max-width:240px;"><c:out value="${r.stopsSummary}"/></td>
                    <td><span class="badge badge-${r.status}"><c:out value="${r.status}"/></span></td>
                    <td>
                        <div class="actions-inline">
                            <a href="${pageContext.request.contextPath}/routes?editRouteId=${r.id}" class="btn btn-sm btn-secondary">Edit</a>
                            <form method="post" action="${pageContext.request.contextPath}/routes" style="margin:0;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${r.id}">
                                <button type="submit" class="btn btn-sm btn-danger"
                                        onclick="return confirm('Delete route ${r.routeCode} and its observations?');">Delete</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h2>Registered College Buses (${buses.size()})</h2>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Bus No</th>
                <th>Registration</th>
                <th>Assigned Route</th>
                <th>Capacity</th>
                <th>Driver</th>
                <th>Phone</th>
                <th>Status</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="b" items="${buses}">
                <tr>
                    <td><strong><c:out value="${b.busNumber}"/></strong></td>
                    <td><c:out value="${b.registrationNo}"/></td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty b.routeCode}">
                                <strong><c:out value="${b.routeCode}"/></strong> - <c:out value="${b.routeName}"/>
                            </c:when>
                            <c:otherwise><span style="color:#64748b;">Unassigned</span></c:otherwise>
                        </c:choose>
                    </td>
                    <td>${b.capacity} seats</td>
                    <td><c:out value="${b.driverName}"/></td>
                    <td><c:out value="${b.driverPhone}"/></td>
                    <td><span class="badge badge-${b.status}"><c:out value="${b.status}"/></span></td>
                    <td>
                        <div class="actions-inline">
                            <a href="${pageContext.request.contextPath}/routes?editBusId=${b.id}" class="btn btn-sm btn-secondary">Edit</a>
                            <form method="post" action="${pageContext.request.contextPath}/buses" style="margin:0;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${b.id}">
                                <button type="submit" class="btn btn-sm btn-danger"
                                        onclick="return confirm('Remove bus ${b.busNumber}?');">Delete</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/footer.jspf" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Extraction Result</title></head>
<body>

<c:if test="${not empty success}">
    <div style="color:green; font-weight:bold;">
        ${success}
    </div>
</c:if>

<h2>Meeting Task Extraction Result</h2>

<p><b>Transcript:</b></p>
<pre>${transcript}</pre>

<h3>Extracted Tasks (Saved to DB)</h3>

<c:forEach var="t" items="${tasks}">
    <div style="border:1px solid #ccc;padding:10px;margin:10px;">
        <b>Task:</b> ${t.title}<br/>
        <b>Description:</b> ${t.description}<br/>
        <b>Assigned To:</b> ${t.assignedTo}<br/>
        <b>Deadline:</b> ${t.deadline}<br/>
        <b>Priority:</b> ${t.priority}<br/>
        <b>Dependency:</b> ${t.dependency}<br/>
        <b>Reason:</b> ${t.reason}<br/>
    </div>
</c:forEach>

<p><a href="/">Process another meeting</a></p>
<p><a href="/tasks">View all saved tasks</a></p>

</body>
</html>

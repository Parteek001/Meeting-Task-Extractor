<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Saved Tasks</title></head>
<body>
<h2>All Saved Tasks</h2>

<c:forEach var="t" items="${tasks}">
    <div style="border:1px solid #ddd;padding:6px;margin:6px;">
        <b>ID:</b> ${t.id} <br/>
        <b>Task:</b> ${t.title} <br/>
        <b>Assigned To:</b> ${t.assignedTo} <br/>
        <b>Priority:</b> ${t.priority} <br/>
        <b>Deadline:</b> ${t.deadline} <br/>
        <b>Description:</b> ${t.description} <br/>
    </div>
</c:forEach>

<p><a href="/">Back</a></p>
</body>
</html>

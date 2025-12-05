<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head><title>Upload Meeting Audio</title></head>
<body>
<h2>Upload Meeting Audio</h2>

<c:if test="${not empty error}">
    <div style="color:red">${error}</div>
</c:if>

<form action="/process-meeting" method="post" enctype="multipart/form-data">
    <label>Select Audio File:</label><br>
    <input type="file" name="file" required><br><br>

    <label>Team Members JSON:</label><br>
    <textarea name="teamMembers" rows="10" cols="80">[
  {"name":"Sakshi","role":"Frontend Developer","skills":["react","javascript","ui"]},
  {"name":"Mohit","role":"Backend Engineer","skills":["database","api","performance"]},
  {"name":"Arjun","role":"Designer","skills":["figma","ui","design"]},
  {"name":"Lata","role":"QA","skills":["testing","automation"]}
]</textarea><br><br>

    <button type="submit">Process Meeting</button>
</form>

<p>
    <a href="/tasks">View all saved tasks</a>
</p>

</body>
</html>

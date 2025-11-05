<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
          crossorigin="anonymous" referrerpolicy="no-referrer" />
</head>
<body>

<jsp:include page="header.jsp" />

<c:if test="${not empty error}">
    <div class="message">
        <span>${error}</span>
        <i class="fa-solid fa-xmark" onclick="this.parentElement.remove();"></i>
    </div>
</c:if>

<main class="auth-container">
    <div class="box">
        <form action="${pageContext.request.contextPath}/login" method="post">
            <h2>Login</h2>

            <div class="inputbox">
                <input type="text" name="identifier" value="${param.identifier}" required>
                <span>Email or Phone</span>
            </div>

            <div class="inputbox">
                <input type="password" name="password" required>
                <span>Password</span>
            </div>

            <div class="links">
                <a href="register.jsp">Register</a>
            </div>

            <input type="submit" value="Login" name="submit">
        </form>
    </div>
</main>

<jsp:include page="footer.jsp" />

<script src="https://kit.fontawesome.com/eedbcd0c96.js" crossorigin="anonymous"></script>
</body>
</html>

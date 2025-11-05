<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Register</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/auth.css">

    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
          crossorigin="anonymous" referrerpolicy="no-referrer"/>
</head>
<body>

<jsp:include page="header.jsp"/>

<c:if test="${not empty error}">
    <div class="message">
        <span>${error}</span>
        <i class="fa-solid fa-xmark" onclick="this.parentElement.remove();"></i>
    </div>
</c:if>

<!-- REGISTER FORM -->
<main class="auth-container">
    <div class="box">
        <form action="${pageContext.request.contextPath}/register" method="post">
            <h2>Register</h2>

            <div class="inputbox">
                <input type="text" name="fullName" required value="${param.fullName}">
                <span>Full Name</span>
            </div>

            <div class="inputbox">
                <input type="email" name="email" required value="${param.email}">
                <span>Email</span>
            </div>

            <div class="inputbox">
                <input type="text" name="phone" required value="${param.phone}">
                <span>Phone</span>
            </div>

            <div class="inputbox">
                <input type="text" name="address" required value="${param.address}">
                <span>Address</span>
            </div>

            <div class="inputbox">
                <input type="text" name="username" required value="${param.username}">
                <span>Username</span>
            </div>

            <div class="inputbox">
                <input type="password" name="password" required>
                <span>Password</span>
            </div>

            <div class="inputbox">
                <input type="password" name="cpassword" required>
                <span>Confirm Password</span>
            </div>

            <div class="links">
                <a href="login.jsp">Already have an account? Login</a>
            </div>

            <input type="submit" value="Register Now" name="submit">
        </form>
    </div>
</main>

<jsp:include page="footer.jsp"/>

<script src="https://kit.fontawesome.com/eedbcd0c96.js" crossorigin="anonymous"></script>
</body>
</html>

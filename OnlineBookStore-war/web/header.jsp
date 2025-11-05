<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>BookStore</title>

        <link rel="stylesheet"
              href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"/>

        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/home.css">
    </head>

    <body>
        <header class="main-header">
            <div class="header-container">

                <div class="logo">
                    <a href="${pageContext.request.contextPath}/home">
                        <img src="${pageContext.request.contextPath}/assets/images/book_logo.png" alt="BookStore Logo">
                        <span>BookStore</span>
                    </a>
                </div>

                <div class="header-actions">
                    <div class="wishlist">
                        <a href="${pageContext.request.contextPath}/wishlist" title="Wishlist">
                            <i class="fa fa-heart"></i>
                            <span class="count">${sessionScope.wishlistSize != null ? sessionScope.wishlistSize : 0}</span>
                        </a>
                    </div>

                    <div class="cart">
                        <a href="${pageContext.request.contextPath}/cart" title="Cart">
                            <i class="fa fa-shopping-cart"></i>
                            <span class="count">${sessionScope.cartSize != null ? sessionScope.cartSize : 0}</span>
                        </a>
                    </div>

                    <div class="user-dropdown">
                        <c:choose>
                            <c:when test="${not empty sessionScope.user}">
                                <div class="user-avatar" id="userBtn">
                                    <c:choose>
                                        <c:when test="${not empty sessionScope.user.avatar}">
                                            <img src="${pageContext.request.contextPath}/assets/avatars/${sessionScope.user.avatar}" alt="User Avatar">
                                        </c:when>
                                        <c:otherwise>
                                            <i class="fa fa-user"></i>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <div class="dropdown-menu" id="userMenu">
                                    <p class="greeting">👋 Hi, <b>${sessionScope.user.fullName}</b></p>
                                    <a href="${pageContext.request.contextPath}/profile"><i class="fa fa-user-circle"></i> My Profile</a>
                                    <a href="${pageContext.request.contextPath}/orders"><i class="fa fa-box"></i> My Orders</a>
                                    <a href="${pageContext.request.contextPath}/logout" class="logout"><i class="fa fa-sign-out-alt"></i> Logout</a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="auth-links">
                                    <a href="${pageContext.request.contextPath}/login.jsp">Login</a> /
                                    <a href="${pageContext.request.contextPath}/register.jsp">Register</a>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="menu-toggle" id="menuToggle">
                        <i class="fa fa-bars"></i>
                    </div>
                </div>
            </div>

            <nav class="navbar" id="navbar">
                <a href="${pageContext.request.contextPath}/home">Home</a>
                <a href="${pageContext.request.contextPath}/about.jsp">About</a>
                <a href="${pageContext.request.contextPath}/books">Shop</a>
                <a href="${pageContext.request.contextPath}/feedback">Contact</a>
                <a href="${pageContext.request.contextPath}/orders">Orders</a>
            </nav>
        </header>

        <script>
            document.addEventListener("DOMContentLoaded", () => {
                const userBtn = document.getElementById("userBtn");
                const userMenu = document.getElementById("userMenu");
                const menuToggle = document.getElementById("menuToggle");
                const navbar = document.getElementById("navbar");

                if (userBtn && userMenu) {
                    userBtn.addEventListener("click", () => userMenu.classList.toggle("active"));
                    document.addEventListener("click", e => {
                        if (!userBtn.contains(e.target) && !userMenu.contains(e.target))
                            userMenu.classList.remove("active");
                    });
                }

                if (menuToggle && navbar) {
                    menuToggle.addEventListener("click", () => navbar.classList.toggle("active"));
                }
            });
        </script>
    </body>
</html>

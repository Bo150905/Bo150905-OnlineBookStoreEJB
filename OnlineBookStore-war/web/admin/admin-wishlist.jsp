<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Admin - Wishlist</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css"/>
    </head>
    <body>
        <jsp:include page="admin-header.jsp"/>

        <div class="main-content">
            <h1 class="title">📚 Manage Wishlist</h1>

            <form class="search-form" method="get" action="${pageContext.request.contextPath}/admin/wishlist">
                <input type="text" name="keyword" placeholder="Search by username or book title..."
                       value="${param.keyword}"/>
                <button type="submit" class="btn btn-primary">Search</button>
            </form>

            <div class="admin_box_container">
                <div class="header-flex">
                    <h2 class="title">Wishlist Items</h2>
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>User</th>
                            <th>Book</th>
                            <th>Cover</th>
                            <th>Created At</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="w" items="${wishlist}">
                            <tr>
                                <td>${w.wishlistId}</td>
                                <td>${w.userId.username}</td>
                                <td>${w.bookId.title}</td>
                                <td>
                                    <c:if test="${not empty w.bookId.coverImage}">
                                        <img src="${pageContext.request.contextPath}/assets/images/${w.bookId.coverImage}"
                                             alt="${w.bookId.title}" width="60" height="80"
                                             style="object-fit:cover; border-radius:6px;"/>
                                    </c:if>
                                </td>
                                <td><fmt:formatDate value="${w.createdAt}" pattern="yyyy-MM-dd HH:mm"/></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div class="pagination">
                    <c:if test="${totalPages > 1}">
                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <c:choose>
                                <c:when test="${i == currentPage}">
                                    <span class="page-btn active">${i}</span>
                                </c:when>
                                <c:otherwise>
                                    <a href="${pageContext.request.contextPath}/admin/wishlist?page=${i}&keyword=${param.keyword}"
                                       class="page-btn">${i}</a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </c:if>
                </div>
            </div>
        </div>

    </body>
</html>

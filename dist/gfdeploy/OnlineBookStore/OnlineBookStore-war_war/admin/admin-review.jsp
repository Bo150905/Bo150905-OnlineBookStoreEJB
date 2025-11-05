<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin - Reviews</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css"/>
</head>
<body>

<jsp:include page="admin-header.jsp"/>

<div class="main-content">
    <h1 class="title">Manage Reviews</h1>

    <form class="search-form" method="get" action="${pageContext.request.contextPath}/admin/reviews">
        <input type="text" name="keyword" placeholder="Search by user, book, comment..."
               value="${param.keyword}"/>
        <button type="submit" class="btn btn-primary">Search</button>
    </form>

    <div class="admin_box_container">
        <h2 class="title">Customer Reviews</h2>

        <table class="admin-table">
            <thead>
            <tr>
                <th>ID</th>
                <th>User</th>
                <th>Book</th>
                <th>Rating</th>
                <th>Comment</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${reviews}">
                <tr>
                    <td>${r.reviewId}</td>
                    <td>
                        <c:if test="${not empty r.userId}">
                            ${r.userId.fullName}<br/>
                            <small>(${r.userId.email})</small>
                        </c:if>
                    </td>
                    <td><c:if test="${not empty r.bookId}">${r.bookId.title}</c:if></td>
                    <td>⭐ ${r.rating}</td>
                    <td>${r.comment}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>

        <div class="pagination">
            <c:if test="${totalPages > 1}">
                <div style="text-align:center; margin-top:20px;">

                    <c:if test="${currentPage > 1}">
                        <a class="btn btn-primary"
                           href="${pageContext.request.contextPath}/admin/reviews?page=${currentPage - 1}&keyword=${param.keyword}">
                            Previous
                        </a>
                    </c:if>

                    <c:forEach var="i" begin="1" end="${totalPages}">
                        <c:choose>
                            <c:when test="${i == currentPage}">
                                <span class="btn btn-secondary" style="background:#666; color:white;">${i}</span>
                            </c:when>
                            <c:otherwise>
                                <a class="btn btn-light"
                                   href="${pageContext.request.contextPath}/admin/reviews?page=${i}&keyword=${param.keyword}">
                                    ${i}
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>

                    <c:if test="${currentPage < totalPages}">
                        <a class="btn btn-primary"
                           href="${pageContext.request.contextPath}/admin/reviews?page=${currentPage + 1}&keyword=${param.keyword}">
                            Next
                        </a>
                    </c:if>

                </div>
            </c:if>
        </div>
    </div>
</div>

</body>
</html>

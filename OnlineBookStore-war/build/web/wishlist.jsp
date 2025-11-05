<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>My Wishlist</title>
    <link rel="stylesheet" href="assets/css/style.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main class="wishlist-page">
        <h2>My Wishlist</h2>

        <c:choose>
            <c:when test="${not empty wishlist}">
                <div class="book-container">
                    <c:forEach var="item" items="${wishlist}">
                        <div class="book-card">
                            <a href="bookDetail?id=${item.bookId.bookId}">
                                <c:choose>
                                    <c:when test="${not empty item.bookId.coverImage}">
                                        <img src="assets/images/${item.bookId.coverImage}" alt="${item.bookId.title}">
                                    </c:when>
                                    <c:otherwise>
                                        <img src="assets/images/default-book.png" alt="No Image">
                                    </c:otherwise>
                                </c:choose>
                            </a>

                            <h3>
                                <a href="bookDetail?id=${item.bookId.bookId}">${item.bookId.title}</a>
                            </h3>
                            <p><strong>Author:</strong> ${item.bookId.author}</p>
                            <p><strong>Price:</strong> $${item.bookId.price}</p>

                            <form action="wishlist" method="post">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="bookId" value="${item.bookId.bookId}">
                                <button type="submit">❌ Remove</button>
                            </form>
                        </div>
                    </c:forEach>
                </div>
            </c:when>
            <c:otherwise>
                <p class="no-result">Your wishlist is empty.</p>
            </c:otherwise>
        </c:choose>
    </main>

    <jsp:include page="footer.jsp" />
</body>
</html>

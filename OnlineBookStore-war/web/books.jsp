<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Book Store</title>
    <link rel="stylesheet" href="assets/css/style.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <section class="search-bar">
        <form action="books" method="get">
            <input type="text" name="keyword" placeholder="Search by title..." value="${param.keyword}">
            <button type="submit">Search</button>
        </form>
    </section>

    <form id="filterForm" action="books" method="get">
        <main class="search-page">

            <aside class="filter-sidebar">
                <h3>Filter by</h3>

                <div class="filter-group">
                    <h4>Category</h4>
                    <c:forEach var="cat" items="${categories}">
                        <label>
                            <input type="checkbox" name="categoryId" value="${cat.categoryId}"
                                   <c:if test="${param.categoryId == cat.categoryId.toString()}">checked</c:if>>
                            ${cat.name}
                        </label>
                    </c:forEach>
                </div>

                <div class="filter-group">
                    <h4>Author</h4>
                    <c:forEach var="auth" items="${authors}">
                        <label>
                            <input type="checkbox" name="authorId" value="${auth.authorId}"
                                   <c:if test="${param.authorId == auth.authorId.toString()}">checked</c:if>>
                            ${auth.name}
                        </label>
                    </c:forEach>
                </div>

                <div class="filter-group price-range">
                    <h4>Price Range ($)</h4>
                    <input type="number" name="minPrice" placeholder="Min" value="${param.minPrice}">
                    <input type="number" name="maxPrice" placeholder="Max" value="${param.maxPrice}">
                </div>

                <button type="submit" form="filterForm" class="filter-btn">Apply Filters</button>
            </aside>
    </form>

    <section class="book-container">
        <c:choose>
            <c:when test="${not empty books}">
                <c:forEach var="book" items="${books}">
                    <div class="book-card ${book.stock == 0 ? 'out-of-stock' : ''}">
                        <a href="bookDetail?id=${book.bookId}">
                            <c:choose>
                                <c:when test="${not empty book.coverImage}">
                                    <img src="assets/images/${book.coverImage}" alt="${book.title}">
                                </c:when>
                                <c:otherwise>
                                    <img src="assets/images/default-book.png" alt="No Image">
                                </c:otherwise>
                            </c:choose>
                        </a>

                        <h3><a href="bookDetail?id=${book.bookId}">${book.title}</a></h3>
                        <p><strong>Author:</strong> ${book.authorId.name}</p>
                        <p><strong>Price:</strong> $${book.price}</p>

                        <c:choose>
                            <c:when test="${book.stock == 0}">
                                <button class="btn-disabled" disabled>Out of Stock</button>
                            </c:when>
                            <c:otherwise>
                                <form action="cart" method="post">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="bookId" value="${book.bookId}">
                                    <input type="number" name="quantity" value="1" min="1" class="qty-input">
                                    <button type="submit">Add to Cart</button>
                                </form>
                            </c:otherwise>
                        </c:choose>

                        <form action="wishlist" method="post" class="wishlist-form">
                            <input type="hidden" name="action" value="add">
                            <input type="hidden" name="bookId" value="${book.bookId}">
                            <button type="submit" class="wishlist-btn" title="Add to wishlist">❤️</button>
                        </form>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <p class="no-result">No books available.</p>
            </c:otherwise>
        </c:choose>

        <div class="pagination">
            <c:forEach begin="1" end="${totalPages}" var="i">
                <a href="books?page=${i}" class="${i == currentPage ? 'active' : ''}">${i}</a>
            </c:forEach>
        </div>
    </section>
</main>

<jsp:include page="footer.jsp" />

<script>
    document.querySelectorAll('.wishlist-btn').forEach(btn => {
        btn.addEventListener('click', function () {
            this.classList.toggle('active');
            this.classList.add('heartbeat');
            setTimeout(() => this.classList.remove('heartbeat'), 500);
        });
    });
</script>
</body>
</html>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>${book.title} - Book Detail</title>
        <link rel="stylesheet" href="assets/css/style.css">
    </head>

    <body>
        <jsp:include page="header.jsp" />

        <main class="book-detail-container">

            <c:if test="${not empty error}">
                <div class="error-message" style="color:red; background:#fee; border:1px solid #f99;
                     padding:10px; border-radius:6px; margin-bottom:15px;">
                    ${error}
                </div>
            </c:if>

            <c:choose>
                <c:when test="${not empty book}">
                    <div class="book-detail">
                        <div class="book-image">
                            <c:choose>
                                <c:when test="${not empty book.coverImage}">
                                    <img src="assets/images/${book.coverImage}" alt="${book.title}">
                                </c:when>
                                <c:otherwise>
                                    <img src="assets/images/default-book.png" alt="No Image">
                                </c:otherwise>
                            </c:choose>

                            <c:if test="${book.stock == 0}">
                                <div class="stock-badge">OUT OF STOCK</div>
                            </c:if>
                        </div>

                        <div class="book-info">
                            <div style="position: relative;">
                                <h2>${book.title}</h2>
                                <form action="wishlist" method="post" style="display:inline;">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="bookId" value="${book.bookId}">
                                    <button type="submit" class="wishlist-btn" title="Add to wishlist">❤</button>
                                </form>
                            </div>

                            <p class="author">by ${book.author}</p>
                            <p class="price">${book.price} $</p>
                            <p class="description">${book.description}</p>

                            <c:choose>
                                <c:when test="${book.stock == 0}">
                                    <button disabled class="btn-disabled">Out of Stock</button>
                                </c:when>
                                <c:otherwise>
                                    <form action="cart" method="post" class="add-cart-form">
                                        <input type="hidden" name="action" value="add">
                                        <input type="hidden" name="bookId" value="${book.bookId}">
                                        <label>Quantity:</label>
                                        <input type="number" id="quantity" name="quantity" value="1" min="1" max="${book.stock}">
                                        <button type="submit" class="btn-primary">Add to Cart</button>
                                    </form>
                                    <p class="stock">${book.stock} available</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="reviews-container">
                        <h3>💬 Reviews & Replies</h3>

                        <c:if test="${not empty sessionScope.user}">
                            <form action="review" method="post" class="review-form">
                                <input type="hidden" name="action" value="add">
                                <input type="hidden" name="bookId" value="${book.bookId}">
                                <input type="hidden" id="rating" name="rating" value="0">

                                <label>Rating:</label>
                                <div class="star-rating">
                                    <c:forEach var="i" begin="1" end="5">
                                        <span data-value="${i}">★</span>
                                    </c:forEach>
                                </div>

                                <textarea name="comment" id="comment" placeholder="Share your thoughts..." required>
                                    <c:out value="${param.comment}" />
                                </textarea>
                                <button type="submit" class="btn-primary">Submit Review</button>
                            </form>
                        </c:if>

                        <c:choose>
                            <c:when test="${not empty topLevelReviews}">
                                <c:forEach var="r" items="${topLevelReviews}" varStatus="loop">
                                    <div class="review-item ${loop.index >= 5 ? 'hidden-review' : ''}">
                                        <div class="review-header">
                                            <strong>${r.userId.username}</strong>
                                            <span class="rating-stars">
                                                <c:forEach begin="1" end="${r.rating}">★</c:forEach>
                                                </span>
                                                <small><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm" /></small>
                                        </div>

                                        <p class="review-comment">${r.comment}</p>

                                        <c:if test="${sessionScope.user != null && sessionScope.user.userId == r.userId.userId}">
                                            <div class="review-actions">
                                                <form action="review" method="post" style="display:inline;">
                                                    <input type="hidden" name="action" value="delete">
                                                    <input type="hidden" name="id" value="${r.reviewId}">
                                                    <button type="submit" class="btn-danger">🗑 Delete</button>
                                                </form>
                                                <button type="button" class="btn-secondary"
                                                        onclick="showEditForm(${r.reviewId})">✏ Edit</button>
                                            </div>

                                            <form action="review" method="post" id="editForm-${r.reviewId}" class="edit-form" style="display:none;">
                                                <input type="hidden" name="action" value="edit">
                                                <input type="hidden" name="id" value="${r.reviewId}">
                                                <textarea name="comment" required>${r.comment}</textarea>
                                                <div style="margin-top:8px;">
                                                    <button type="submit" class="btn-primary">Save</button>
                                                    <button type="button" class="btn-light" onclick="hideEditForm(${r.reviewId})">Cancel</button>
                                                </div>
                                            </form>
                                        </c:if>

                                        <c:if test="${not empty sessionScope.user}">
                                            <form action="review" method="post" class="reply-form">
                                                <input type="hidden" name="action" value="reply">
                                                <input type="hidden" name="bookId" value="${book.bookId}">
                                                <input type="hidden" name="parentId" value="${r.reviewId}">
                                                <textarea name="replyText" placeholder="Write a reply..."></textarea>
                                                <button type="submit" class="btn-light">Reply</button>
                                            </form>
                                        </c:if>

                                        <c:if test="${not empty repliesMap[r.reviewId]}">
                                            <div class="replies">
                                                <c:forEach var="rep" items="${repliesMap[r.reviewId]}">
                                                    <div class="reply-item">
                                                        <strong>${rep.userId.username}</strong>
                                                        <span class="reply-text">${rep.comment}</span>
                                                        <small>
                                                            <fmt:formatDate value="${rep.createdAt}" pattern="dd/MM/yyyy HH:mm" />
                                                        </small>
                                                    </div>
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>

                                <c:if test="${fn:length(topLevelReviews) > 5}">
                                    <button id="showMoreBtn" class="btn-show-more">See More Reviews</button>
                                </c:if>
                            </c:when>
                            <c:otherwise>
                                <p>No reviews yet. Be the first to review!</p>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <script>
                        document.addEventListener("DOMContentLoaded", () => {
                            const stars = document.querySelectorAll(".star-rating span");
                            const ratingInput = document.getElementById("rating");

                            stars.forEach(star => {
                                star.addEventListener("click", () => {
                                    const value = star.dataset.value;
                                    ratingInput.value = value;
                                    stars.forEach(s => s.classList.remove("selected"));
                                    for (let i = 0; i < value; i++)
                                        stars[i].classList.add("selected");
                                });
                            });

                            const reviewForm = document.querySelector(".review-form");
                            if (reviewForm) {
                                reviewForm.addEventListener("submit", e => {
                                    const comment = document.getElementById("comment").value.trim();
                                    if (ratingInput.value === "0") {
                                        alert("⚠️ Please select a star rating before submitting!");
                                        e.preventDefault();
                                    } else if (comment === "") {
                                        alert("⚠️ Please enter your review before submitting!");
                                        e.preventDefault();
                                    }
                                });
                            }

                            document.querySelectorAll(".reply-form").forEach(form => {
                                form.addEventListener("submit", e => {
                                    const text = form.querySelector("textarea").value.trim();
                                    if (text === "") {
                                        alert("⚠️ Reply cannot be empty!");
                                        e.preventDefault();
                                    }
                                });
                            });

                            document.querySelectorAll(".edit-form").forEach(form => {
                                form.addEventListener("submit", e => {
                                    const text = form.querySelector("textarea").value.trim();
                                    if (text === "") {
                                        alert("⚠️ Review cannot be empty when editing!");
                                        e.preventDefault();
                                    }
                                });
                            });

                            const showMoreBtn = document.getElementById("showMoreBtn");
                            if (showMoreBtn) {
                                showMoreBtn.addEventListener("click", () => {
                                    document.querySelectorAll(".hidden-review").forEach(el => el.style.display = "block");
                                    showMoreBtn.style.display = "none";
                                });
                            }
                        });

                        function showEditForm(id) {
                            const form = document.getElementById("editForm-" + id);
                            if (form)
                                form.style.display = "block";
                        }

                        function hideEditForm(id) {
                            const form = document.getElementById("editForm-" + id);
                            if (form)
                                form.style.display = "none";
                        }
                    </script>

                </c:when>
                <c:otherwise>
                    <p class="not-found">❌ Book not found!</p>
                </c:otherwise>
            </c:choose>
        </main>

        <jsp:include page="footer.jsp" />
    </body>
</html>

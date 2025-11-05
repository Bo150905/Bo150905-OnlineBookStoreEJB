<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Admin - Books</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css"/>
    </head>
    <body>
        <jsp:include page="admin-header.jsp"/>

        <div class="main-content">
            <h1 class="title">Manage Books</h1>

            <c:if test="${not empty sessionScope.successMessage}">
                <div style="color:green; font-weight:bold; margin-bottom:10px; text-align:center;">
                    ${sessionScope.successMessage}
                </div>
                <c:remove var="successMessage" scope="session"/>
            </c:if>

            <div id="bookForm" class="form-card">
                <div class="form-content">
                    <span style="float:right; cursor:pointer; font-size:18px; color:#999;" onclick="hideForm()">✖</span>
                    <h2 id="formTitle">Add Book</h2>

                    <c:if test="${not empty errorMessage}">
                        <div style="color:red; font-weight:bold; margin-bottom:10px; text-align:center;">
                            ${errorMessage}
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/admin/books"
                          enctype="multipart/form-data" class="admin-form"
                          onsubmit="return validateForm()">

                        <input type="hidden" name="id" id="bookId"/>

                        <input type="text" name="title" id="title"
                               placeholder="Enter Book Title" required/>

                        <select name="authorId" id="authorId" required>
                            <option value="">-- Select Author --</option>
                            <c:forEach var="a" items="${authors}">
                                <!-- ⚙️ sửa 'a.name' thành 'a.authorName' nếu entity Authors có thuộc tính này -->
                                <option value="${a.authorId}">${a.name}</option>
                            </c:forEach>
                        </select>

                        <textarea name="description" id="description" placeholder="Enter Description" required></textarea>

                        <input type="number" step="0.01" name="price" id="price"
                               placeholder="Enter Book Price" required min="0"/>

                        <input type="number" name="stock" id="stock"
                               placeholder="Enter Stock Quantity" required min="0"/>

                        <select name="categoryId" id="categoryId" required>
                            <option value="">-- Select Category --</option>
                            <c:forEach var="c" items="${categories}">
                                <option value="${c.categoryId}">${c.name}</option>
                            </c:forEach>
                        </select>

                        <input type="file" name="coverImage"/>
                        <div id="previewContainer" class="preview-img" style="display:none;">
                            <img id="previewImg" src="" width="120"/>
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn-primary" id="submitBtn">Add Book</button>
                            <button type="button" class="btn btn-danger" onclick="hideForm()">Cancel</button>
                        </div>
                    </form>
                </div>
            </div>

            <form class="search-form" method="get" action="${pageContext.request.contextPath}/admin/books">
                <input type="text" name="keyword" placeholder="Search by title or author..." value="${param.keyword}"/>
                <button type="submit" class="btn btn-primary">Search</button>
            </form>

            <div class="admin_box_container">
                <div class="header-flex">
                    <h2 class="title">Book List</h2>
                    <button class="btn btn-success" onclick="showAddForm()">+ Add Book</button>
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Cover</th>
                            <th>Title</th>
                            <th>Author</th>
                            <th>Description</th>
                            <th>Price</th>
                            <th>Stock</th>
                            <th>Category</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="b" items="${books}">
                            <tr class="${b.stock == 0 ? 'out-of-stock' : ''}">
                                <td>${b.bookId}</td>
                                <td>
                                    <img src="${pageContext.request.contextPath}/assets/images/${empty b.coverImage ? 'default.jpg' : b.coverImage}"
                                         alt="${b.title}" width="60" height="80"
                                         style="object-fit:cover; border-radius:6px;"/>
                                </td>
                                <td>
                                    ${b.title}
                                    <c:if test="${b.stock == 0}">
                                        <span style="color:red; font-weight:bold;"> (Out of Stock)</span>
                                    </c:if>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${not empty b.authorId}">
                                            ${b.authorId.name}
                                        </c:when>
                                        <c:otherwise>${b.author}</c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${fn:length(b.description) > 100}">
                                            ${fn:substring(b.description, 0, 100)}...
                                        </c:when>
                                        <c:otherwise>${b.description}</c:otherwise>
                                    </c:choose>
                                </td>

                                <td>$ ${b.price}</td>
                                <td>${b.stock}</td>
                                <td><c:if test="${not empty b.categoryId}">${b.categoryId.name}</c:if></td>
                                    <td>
                                        <button type="button" class="btn btn-primary"
                                                onclick="showUpdateForm('${b.bookId}', '${fn:escapeXml(b.title)}',
                                                            '${b.authorId != null ? b.authorId.authorId : ""}',
                                                            '${fn:escapeXml(b.description)}',
                                                            '${b.price}', '${b.stock}',
                                                            '${b.categoryId != null ? b.categoryId.categoryId : ""}',
                                                            '${b.coverImage}')">
                                        Edit
                                    </button>

                                    <a class="btn btn-danger"
                                       href="${pageContext.request.contextPath}/admin/books?action=delete&id=${b.bookId}"
                                       onclick="return confirm('Delete this book?');">Delete</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <c:if test="${totalPages > 1}">
                    <div style="text-align:center; margin-top:20px;">
                        <c:if test="${currentPage > 1}">
                            <a class="btn btn-primary"
                               href="${pageContext.request.contextPath}/admin/books?page=${currentPage - 1}&keyword=${param.keyword}">Previous</a>
                        </c:if>

                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <c:choose>
                                <c:when test="${i == currentPage}">
                                    <span class="btn btn-secondary" style="background:#666; color:white;">${i}</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="btn btn-light"
                                       href="${pageContext.request.contextPath}/admin/books?page=${i}&keyword=${param.keyword}">${i}</a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>

                        <c:if test="${currentPage < totalPages}">
                            <a class="btn btn-primary"
                               href="${pageContext.request.contextPath}/admin/books?page=${currentPage + 1}&keyword=${param.keyword}">Next</a>
                        </c:if>
                    </div>
                </c:if>

            </div>
        </div>

        <script>
            function showAddForm() {
                document.getElementById("bookForm").classList.add("active");
                document.getElementById("formTitle").innerText = "Add Book";
                document.getElementById("submitBtn").innerText = "Add Book";
                document.querySelector(".admin-form").reset();
                document.getElementById("previewContainer").style.display = "none";
            }

            function showUpdateForm(id, title, authorId, description, price, stock, categoryId, coverImage) {
                document.getElementById("bookForm").classList.add("active");
                document.getElementById("formTitle").innerText = "Edit Book";
                document.getElementById("submitBtn").innerText = "Update Book";
                document.getElementById("bookId").value = id;
                document.getElementById("title").value = title;
                document.getElementById("authorId").value = authorId;
                document.getElementById("description").value = description;
                document.getElementById("price").value = price;
                document.getElementById("stock").value = stock;
                document.getElementById("categoryId").value = categoryId;

                if (coverImage) {
                    document.getElementById("previewImg").src =
                            "${pageContext.request.contextPath}/assets/images/" + coverImage;
                    document.getElementById("previewContainer").style.display = "block";
                } else {
                    document.getElementById("previewContainer").style.display = "none";
                }
            }

            function hideForm() {
                document.getElementById("bookForm").classList.remove("active");
            }

            function validateForm() {
                const title = document.getElementById("title").value.trim();
                const authorId = document.getElementById("authorId").value;
                const categoryId = document.getElementById("categoryId").value;
                const price = document.getElementById("price").value;
                const stock = document.getElementById("stock").value;

                if (title === "") {
                    alert("Title cannot be empty");
                    return false;
                }
                if (authorId === "") {
                    alert("Please select an author");
                    return false;
                }
                if (categoryId === "") {
                    alert("Please select a category");
                    return false;
                }
                if (price === "" || isNaN(price) || parseFloat(price) < 0) {
                    alert("Price must be a non-negative number");
                    return false;
                }
                if (stock === "" || isNaN(stock) || parseInt(stock) < 0) {
                    alert("Stock must be a non-negative number");
                    return false;
                }
                return true;
            }
        </script>
    </body>
</html>

<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Admin - Authors</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css"/>
    </head>
    <body>
        <jsp:include page="admin-header.jsp"/>

        <div class="main-content">
            <h1 class="title">Manage Authors</h1>

            <c:if test="${not empty sessionScope.errorMessage}">
                <div class="alert alert-danger" style="color:red; font-weight:bold; margin-bottom:15px;">
                    ${sessionScope.errorMessage}
                </div>
                <c:remove var="errorMessage" scope="session"/>
            </c:if>

            <c:if test="${not empty sessionScope.successMessage}">
                <div class="alert alert-success" style="color:green; font-weight:bold; margin-bottom:15px;">
                    ${sessionScope.successMessage}
                </div>
                <c:remove var="successMessage" scope="session"/>
            </c:if>

            <div id="authorForm" class="form-card">
                <div class="form-content">
                    <span style="float:right; cursor:pointer; font-size:18px; color:#999;" onclick="hideForm()">✖</span>
                    <h2 id="formTitle">Add Author</h2>
                    <form method="post" action="${pageContext.request.contextPath}/admin/authors"
                          enctype="multipart/form-data" class="admin-form">
                        <input type="hidden" name="id" id="authorId"/>

                        <input type="text" name="name" id="name" placeholder="Enter Author Name" required/>
                        <textarea name="biography" id="biography" placeholder="Enter Biography"></textarea>
                        <input type="file" name="photo" accept="image/*" onchange="previewImage(event)"/>
                        <div id="previewContainer" class="preview-img" style="display:none; margin-top:10px;">
                            <img id="previewImg" src="" width="120" style="border-radius:8px; object-fit:cover;"/>
                        </div>

                        <div class="form-actions" style="margin-top:15px;">
                            <button type="submit" class="btn btn-primary" id="submitBtn">Add Author</button>
                            <button type="button" class="btn btn-danger" onclick="hideForm()">Cancel</button>
                        </div>
                    </form>
                </div>
            </div>

            <form class="search-form" method="get" action="${pageContext.request.contextPath}/admin/authors">
                <input type="text" name="keyword" placeholder="Search author name..." value="${param.keyword}"/>
                <button type="submit" class="btn btn-primary">Search</button>
            </form>

            <div class="admin_box_container">
                <div class="header-flex">
                    <h2 class="title">Author List</h2>
                    <button class="btn btn-success" onclick="showAddForm()">+ Add Author</button>
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Photo</th>
                            <th>Name</th>
                            <th>Biography</th>
                            <th>Created At</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="a" items="${authors}">
                            <tr>
                                <td>${a.authorId}</td>
                                <td>
                                    <c:if test="${not empty a.photo}">
                                        <img src="${pageContext.request.contextPath}/assets/avatars/${a.photo}"
                                             alt="${a.name}" width="60" height="60"
                                             style="object-fit:cover; border-radius:6px;"/>
                                    </c:if>
                                </td>
                                <td>${a.name}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${fn:length(a.biography) > 80}">
                                            ${fn:substring(a.biography, 0, 80)}...
                                        </c:when>
                                        <c:otherwise>
                                            ${a.biography}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${a.createdAt}</td>
                                <td>
                                    <button type="button" class="btn btn-primary"
                                            onclick="showUpdateForm('${a.authorId}', '${fn:escapeXml(a.name)}', '${fn:escapeXml(a.biography)}', '${a.photo}')">
                                        Edit
                                    </button>
                                    <a class="btn btn-danger"
                                       href="${pageContext.request.contextPath}/admin/authors?action=delete&id=${a.authorId}"
                                       onclick="return confirm('Delete this author?');">
                                        Delete
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <c:if test="${totalPages > 1}">
                    <div class="pagination">
                        <c:if test="${currentPage > 1}">
                            <a href="${pageContext.request.contextPath}/admin/authors?page=${currentPage - 1}&keyword=${param.keyword}"
                               class="page-btn">« Prev</a>
                        </c:if>

                        <c:forEach var="i" begin="1" end="${totalPages}">
                            <a href="${pageContext.request.contextPath}/admin/authors?page=${i}&keyword=${param.keyword}"
                               class="page-btn ${i == currentPage ? 'active' : ''}">${i}</a>
                        </c:forEach>

                        <c:if test="${currentPage < totalPages}">
                            <a href="${pageContext.request.contextPath}/admin/authors?page=${currentPage + 1}&keyword=${param.keyword}"
                               class="page-btn">Next »</a>
                        </c:if>
                    </div>
                </c:if>

            </div>
        </div>

        <script>
            function showAddForm() {
                document.getElementById("authorForm").classList.add("active");
                document.getElementById("formTitle").innerText = "Add Author";
                document.getElementById("submitBtn").innerText = "Add Author";
                document.getElementById("authorId").value = "";
                document.getElementById("name").value = "";
                document.getElementById("biography").value = "";
                document.getElementById("previewContainer").style.display = "none";
            }

            function showUpdateForm(id, name, biography, photo) {
                document.getElementById("authorForm").classList.add("active");
                document.getElementById("formTitle").innerText = "Edit Author";
                document.getElementById("submitBtn").innerText = "Update Author";
                document.getElementById("authorId").value = id;
                document.getElementById("name").value = name;
                document.getElementById("biography").value = biography;
                if (photo) {
                    document.getElementById("previewImg").src =
                            "${pageContext.request.contextPath}/assets/avatars/" + photo;
                    document.getElementById("previewContainer").style.display = "block";
                } else {
                    document.getElementById("previewContainer").style.display = "none";
                }
            }

            function hideForm() {
                document.getElementById("authorForm").classList.remove("active");
            }

            function previewImage(event) {
                const img = document.getElementById("previewImg");
                const container = document.getElementById("previewContainer");
                const file = event.target.files[0];
                if (file) {
                    img.src = URL.createObjectURL(file);
                    container.style.display = "block";
                } else {
                    container.style.display = "none";
                }
            }
        </script>
    </body>
</html>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile</title>
    <link rel="stylesheet" href="assets/css/style.css">
</head>
<body>

<%@ include file="header.jsp" %>

<div class="profile-container">
    <h2>My Profile</h2>

    <c:if test="${not empty error}">
        <div class="message error">
            <span>${error}</span>
        </div>
    </c:if>

    <c:if test="${not empty message}">
        <div class="message success">
            <span>${message}</span>
        </div>
    </c:if>

    <div id="profile-view" class="profile-view">
        <div class="avatar-box">
            <c:choose>
                <c:when test="${not empty sessionScope.user.avatar}">
                    <img id="previewImg"
                         src="${pageContext.request.contextPath}/assets/avatars/${sessionScope.user.avatar}"
                         alt="Avatar">
                </c:when>
                <c:otherwise>
                    <img id="previewImg"
                         src="${pageContext.request.contextPath}/assets/images/default-avatar.jpg"
                         alt="Avatar">
                </c:otherwise>
            </c:choose>
        </div>

        <div class="profile-info">
            <p><strong>Full Name:</strong> ${sessionScope.user.fullName}</p>
            <p><strong>Email:</strong> ${sessionScope.user.email}</p>
            <p><strong>Phone:</strong> ${sessionScope.user.phone}</p>
            <p><strong>Address:</strong> ${sessionScope.user.address}</p>
        </div>

        <button id="editBtn" class="btn red">Edit Profile</button>
    </div>

    <form id="editForm" action="${pageContext.request.contextPath}/profile" method="post"
          enctype="multipart/form-data" class="profile-form" style="display: none;">
        <label>Full Name</label>
        <input type="text" name="fullName" value="${sessionScope.user.fullName}" required>

        <label>Email</label>
        <input type="email" name="email" value="${sessionScope.user.email}" required>

        <label>Phone</label>
        <input type="text" name="phone" value="${sessionScope.user.phone}">

        <label>Address</label>
        <input type="text" name="address" value="${sessionScope.user.address}">

        <label>Change Avatar</label>
        <input type="file" name="avatar" accept="image/*" onchange="previewImage(event)">

        <div class="form-buttons">
            <button type="submit" class="btn red">Save Changes</button>
            <button type="button" class="btn cancel" id="cancelBtn">Cancel</button>
        </div>
    </form>
</div>

<%@ include file="footer.jsp" %>

<script>
    const editBtn = document.getElementById("editBtn");
    const editForm = document.getElementById("editForm");
    const profileView = document.getElementById("profile-view");
    const cancelBtn = document.getElementById("cancelBtn");

    editBtn.addEventListener("click", () => {
        profileView.style.display = "none";
        editForm.style.display = "block";
    });

    cancelBtn.addEventListener("click", () => {
        editForm.style.display = "none";
        profileView.style.display = "block";
    });

    function previewImage(event) {
        const file = event.target.files[0];
        const preview = document.getElementById("previewImg");
        if (file) {
            preview.src = URL.createObjectURL(file);
        }
    }
</script>

</body>
</html>

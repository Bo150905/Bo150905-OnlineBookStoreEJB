<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Admin - Orders</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css"/>
    </head>
    <body>
        <jsp:include page="admin-header.jsp"/>

        <div class="main-content">
            <h1 class="title">📦 Manage Orders</h1>

            <form class="search-form" method="get" action="${pageContext.request.contextPath}/admin/orders">
                <input type="text" name="keyword" placeholder="Search by user email or ID..." value="${param.keyword}">
                <button type="submit" class="btn btn-primary">Search</button>
            </form>

            <div class="admin_box_container">
                <div class="header-flex">
                    <h2 class="title">Order List</h2>
                </div>

                <table class="admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>User</th>
                            <th>Total</th>
                            <th>Status</th>
                            <th>Payment</th>
                            <th>Address</th>
                            <th>Phone</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="o" items="${orders}">
                            <tr>
                                <td>#${o.orderId}</td>
                                <td>${o.userId.email}</td>
                                <td>$ ${o.totalAmount}</td>
                                <td>${o.status}</td>
                                <td>${o.paymentStatus}</td>
                                <td>${o.shippingAddress}</td>
                                <td>${o.phone}</td>
                                <td>
                                    <button type="button" class="btn btn-primary"
                                            onclick="showEditForm('${o.orderId}', '${o.status}', '${o.paymentStatus}', '${o.shippingAddress}', '${o.phone}')">
                                        Edit
                                    </button>
                                    <a href="${pageContext.request.contextPath}/admin/orders?action=delete&id=${o.orderId}"
                                       class="btn btn-danger"
                                       onclick="return confirm('Delete order #${o.orderId}?');">Delete</a>
                                    <button type="button" class="btn btn-success" onclick="toggleProducts('${o.orderId}')">
                                        View Items
                                    </button>
                                </td>
                            </tr>

                            <tr id="products-${o.orderId}" style="display:none;">
                                <td colspan="8">
                                    <table class="wishlist-table">
                                        <thead>
                                            <tr>
                                                <th>Book Title</th>
                                                <th>Quantity</th>
                                                <th>Price</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="item" items="${o.orderItemsCollection}">
                                                <tr>
                                                    <td>${item.bookId.title}</td>
                                                    <td>${item.quantity}</td>
                                                    <td>$ ${item.price}</td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <c:if test="${totalPages > 1}">
                    <div class="pagination">
                        <c:if test="${currentPage > 1}">
                            <a href="${pageContext.request.contextPath}/admin/orders?page=${currentPage - 1}&keyword=${param.keyword}" class="page-btn">&laquo; Prev</a>
                        </c:if>

                        <c:forEach begin="1" end="${totalPages}" var="i">
                            <a href="${pageContext.request.contextPath}/admin/orders?page=${i}&keyword=${param.keyword}"
                               class="page-btn ${i == currentPage ? 'active' : ''}">
                                ${i}
                            </a>
                        </c:forEach>

                        <c:if test="${currentPage < totalPages}">
                            <a href="${pageContext.request.contextPath}/admin/orders?page=${currentPage + 1}&keyword=${param.keyword}" class="page-btn">Next &raquo;</a>
                        </c:if>
                    </div>
                </c:if>
            </div>
        </div>

        <div id="orderForm" class="form-card">
            <div class="form-content">
                <span style="float:right; cursor:pointer; font-size:18px; color:#999;" onclick="hideForm()">✖</span>
                <h2>Edit Order</h2>

                <form method="post" action="${pageContext.request.contextPath}/admin/orders" class="admin-form">
                    <input type="hidden" name="id" id="orderId"/>

                    <label>Status</label>
                    <select name="status" id="status">
                        <option value="pending">Pending</option>
                        <option value="confirmed">Confirmed</option>
                        <option value="cancelled">Cancelled</option>
                    </select>

                    <label>Payment Status</label>
                    <select name="payment_status" id="paymentStatus">
                        <option value="unpaid">Unpaid</option>
                        <option value="paid">Paid</option>
                    </select>

                    <div class="form-actions">
                        <button type="submit" class="btn btn-success">Save</button>
                        <button type="button" class="btn btn-danger" onclick="hideForm()">Cancel</button>
                    </div>
                </form>
            </div>
        </div>

        <script>
            function showEditForm(id, status, payment, address, phone) {
                document.getElementById("orderForm").classList.add("active");
                document.getElementById("orderId").value = id;
                document.getElementById("status").value = status;
                document.getElementById("paymentStatus").value = payment;
            }

            function hideForm() {
                document.getElementById("orderForm").classList.remove("active");
            }

            function toggleProducts(orderId) {
                const row = document.getElementById("products-" + orderId);
                row.style.display = row.style.display === "none" ? "table-row" : "none";
            }
        </script>

    </body>
</html>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Checkout</title>
        <link rel="stylesheet" href="assets/css/style.css">
    </head>

    <body>
        <jsp:include page="header.jsp" />

        <main class="checkout-container">

            <section class="checkout-left">
                <h2>Checkout</h2>

                <c:if test="${not empty error}">
                    <div style="color:red; background:#ffe6e6; padding:10px; border-radius:6px; margin-bottom:15px;">
                        ⚠️ ${error}
                    </div>
                </c:if>

                <c:if test="${not empty cartItems}">
                    <h3>Billing Details</h3>
                    <form action="checkout" method="post">
                        <label>Phone *</label>
                        <input type="text" name="phone" 
                               value="${user.phone != null ? user.phone : ''}"
                               placeholder="Enter phone number" required pattern="[0-9]{9,11}">

                        <label>Address *</label>
                        <input type="text" name="address" 
                               value="${user.address != null ? user.address : ''}"
                               placeholder="Enter shipping address" required minlength="5">

                        <label>Note (optional)</label>
                        <textarea name="note" maxlength="200" placeholder="Add a note (max 200 characters)"></textarea>

                        <label>Payment Method *</label>
                        <select name="paymentMethod" required>
                            <option value="">-- Select Payment Method --</option>
                            <option value="COD">Cash on Delivery</option>
                            <option value="BankTransfer">Bank Transfer</option>
                            <option value="CreditCard">Credit Card</option>
                        </select>

                        <input type="hidden" name="shipping" value="${shipping}">

                        <button type="submit" class="btn-checkout">Place Order</button>
                    </form>
                </c:if>

                <c:if test="${empty cartItems}">
                    <p>Your cart is empty. <a href="books">Continue Shopping</a></p>
                </c:if>
            </section>

            <aside class="checkout-right">
                <h3>Your Order</h3>
                <c:if test="${not empty cartItems}">
                    <div class="order-summary">
                        <table style="width:100%;">
                            <tr>
                                <th style="text-align:left;">Product</th>
                                <th style="text-align:right;">Subtotal</th>
                            </tr>
                            <c:forEach var="item" items="${cartItems}">
                                <c:set var="itemTotal" value="${item.bookId.price * item.quantity}" />
                                <tr>
                                    <td>${item.bookId.title} × ${item.quantity}</td>
                                    <td style="text-align:right;">$${itemTotal}</td>
                                </tr>
                            </c:forEach>
                        </table>

                        <hr>
                        <p><strong>Subtotal:</strong> $${subtotal}</p>
                        <p><strong>Shipping:</strong> $${shipping}</p>
                        <hr>
                        <p><strong>Total:</strong> $${total}</p>
                    </div>
                </c:if>
            </aside>

        </main>

        <jsp:include page="footer.jsp" />
    </body>
</html>

<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Shopping Cart</title>
        <link rel="stylesheet" href="assets/css/style.css">
    </head>
    <body>
        <jsp:include page="header.jsp" />

        <main class="cart-container">
            <h2>Shopping Cart</h2>

            <c:if test="${empty cartItems}">
                <p class="empty-cart">Your cart is empty.</p>
                <div class="return-shop">
                    <a href="books" class="btn-return">← Return To Shop</a>
                </div>
            </c:if>

            <c:if test="${not empty cartItems}">
                <div class="cart-content">
                    <div class="cart-table">
                        <table>
                            <thead>
                                <tr>
                                    <th>Thumbnail</th>
                                    <th>Product Title</th>
                                    <th>Price</th>
                                    <th>Quantity</th>
                                    <th>Total</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:set var="subtotal" value="0" />
                                <c:forEach var="item" items="${cartItems}">
                                    <c:set var="itemTotal" value="${item.bookId.price * item.quantity}" />
                                    <c:set var="subtotal" value="${subtotal + itemTotal}" />

                                    <tr>
                                        <td>
                                            <img src="assets/images/${item.bookId.coverImage}" 
                                                 alt="${item.bookId.title}" class="cart-img">
                                        </td>
                                        <td>${item.bookId.title}</td>
                                        <td>$${item.bookId.price}</td>
                                        <td>
                                            <form action="cart" method="post" class="update-form">
                                                <input type="hidden" name="cartId" value="${item.cartId}">
                                                <input type="number" name="quantity" value="${item.quantity}" min="1" class="qty-input">
                                                <button type="submit" name="action" value="update" class="btn-update">⟳</button>
                                            </form>
                                        </td>
                                        <td>$${itemTotal}</td>
                                        <td>
                                            <form action="cart" method="post">
                                                <input type="hidden" name="cartId" value="${item.cartId}">
                                                <button type="submit" name="action" value="delete" class="btn-delete">✕</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>

                        <div class="return-shop">
                            <a href="books" class="btn-return">← Return To Shop</a>
                        </div>
                    </div>

                    <aside class="order-summary">
                        <h3>Order Detail</h3>
                        <hr>
                        <p><strong>Subtotal:</strong> $<span id="subtotal">${subtotal}</span></p>

                        <div class="shipping">
                            <p><strong>Shipping:</strong></p>
                            <label>
                                <input type="radio" name="shipping" value="5" checked>
                                Standard Shipping ($5.00)
                            </label><br>
                            <label>
                                <input type="radio" name="shipping" value="0">
                                Free Local Pickup ($0.00)
                            </label>
                        </div>

                        <hr>
                        <p class="total">
                            <strong>Total:</strong> $<span id="total">${subtotal + 5}</span>
                        </p>

                        <form action="checkout" method="get">
                            <input type="hidden" name="shipping" id="selectedShipping" value="5">
                            <button type="submit" class="btn-checkout">Proceed to Checkout</button>
                        </form>
                    </aside>
                </div>
            </c:if>
        </main>

        <jsp:include page="footer.jsp" />

        <script>
            const subtotal = parseFloat(document.getElementById('subtotal')?.innerText || 0);
            const totalElement = document.getElementById('total');
            const shippingRadios = document.querySelectorAll('input[name="shipping"]');
            const hiddenShipping = document.getElementById('selectedShipping');

            shippingRadios.forEach(radio => {
                radio.addEventListener('change', () => {
                    const shippingCost = parseFloat(radio.value);
                    const total = subtotal + shippingCost;
                    totalElement.textContent = total.toFixed(2);
                    hiddenShipping.value = shippingCost; // Cập nhật form ẩn
                });
            });
        </script>
    </body>
</html>

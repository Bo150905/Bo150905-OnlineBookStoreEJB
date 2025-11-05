<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<footer class="footer">
    <link rel="stylesheet" href="assets/css/footer.css">

    <div class="footer-container">

        <div class="footer-column">
            <h3 class="footer-title">📚 About BookStore</h3>
            <p>
                Your trusted online bookstore. Bringing knowledge, wisdom, and inspiration to readers worldwide.
            </p>
            <div class="footer-socials">
                <a href="#"><i class="fab fa-facebook-f"></i></a>
                <a href="#"><i class="fab fa-instagram"></i></a>
                <a href="#"><i class="fab fa-twitter"></i></a>
                <a href="#"><i class="fab fa-youtube"></i></a>
            </div>
        </div>

        <div class="footer-column">
            <h3 class="footer-title">🔗 Quick Links</h3>
            <ul>
                <li><a href="${pageContext.request.contextPath}/home">Home</a></li>
                <li><a href="${pageContext.request.contextPath}/books">Books</a></li>
                <li><a href="${pageContext.request.contextPath}/cart">Cart</a></li>
                <li><a href="${pageContext.request.contextPath}/contact.jsp">Contact Us</a></li>
                <li><a href="${pageContext.request.contextPath}/about.jsp">About Us</a></li>
            </ul>
        </div>

        <div class="footer-column">
            <h3 class="footer-title">📞 Contact</h3>
            <p><i class="fas fa-envelope"></i> bopham935@gmail.com</p>
            <p><i class="fas fa-phone"></i> +84 383 312 321</p>
            <p><i class="fas fa-map-marker-alt"></i> 123 Cai Rang, Can Tho, Vietnam</p>
        </div>

        <div class="footer-column">
            <h3 class="footer-title">💌 Subscribe</h3>
            <p>Get the latest deals and book news delivered straight to your inbox!</p>
            <form class="newsletter-form">
                <input type="email" placeholder="Your email address" required>
                <button type="submit">Subscribe</button>
            </form>
        </div>
    </div>

    <hr class="footer-divider">

    <div class="footer-bottom">
        <div class="payment-icons">
            <img src="assets/payments/visa.png" alt="Visa">
            <img src="assets/payments/mastercard.png" alt="MasterCard">
            <img src="assets/payments/paypal.png" alt="PayPal">
            <img src="assets/payments/momo.png" alt="MoMo">
        </div>
        <p>© 2025 <strong>BookStore</strong> — Designed with ❤️ by A23130</p>
    </div>

    <script src="https://kit.fontawesome.com/a076d05399.js" crossorigin="anonymous"></script>
</footer>

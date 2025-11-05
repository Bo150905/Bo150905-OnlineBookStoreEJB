<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Contact Us | BookStore</title>
        <link rel="stylesheet" href="assets/css/style.css">

    </head>

    <body>
        <jsp:include page="header.jsp"/>

        <section class="contact-hero">
            <h1>📬 Get in Touch</h1>
            <p>We’d love to hear from you! Whether it’s feedback, questions, or suggestions — our team is ready to help.</p>
        </section>

        <main class="feedback-container">

            <c:if test="${not empty sessionScope.msg}">
                <div class="alert">${sessionScope.msg}</div>
                <c:remove var="msg" scope="session"/>
            </c:if>

            <c:if test="${empty sessionScope.user}">
                <p style="text-align:center; color:red; font-weight:bold;">
                    ⚠️ Please <a href="${pageContext.request.contextPath}/login.jsp">log in</a> to send us a message.
                </p>
            </c:if>

            <c:if test="${not empty sessionScope.user}">
                <h2 class="section-title">💌 Send us a message</h2>
                <form action="feedback" method="post" class="feedback-form">
                    <label for="message">Your Message</label>
                    <textarea id="message" name="message" rows="5" placeholder="Type your message here..." required></textarea>
                    <button type="submit" class="btn">Send Message</button>
                </form>
            </c:if>

            <h2 class="section-title">📬 Your Messages</h2>

            <c:if test="${empty feedbacks}">
                <p class="no-feedback" style="text-align:center;">No messages found.</p>
            </c:if>

            <c:if test="${not empty feedbacks}">
                <table class="feedback-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Message</th>
                            <th>Created At</th>
                            <th>Reply</th>
                            <th>Replied At</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="fb" items="${feedbacks}" varStatus="loop">
                            <tr>
                                <td>${loop.index + 1}</td>
                                <td>${fb.message}</td>
                                <td><fmt:formatDate value="${fb.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty fb.reply}">
                                            <span class="feedback-reply">${fb.reply}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="pending">⏳ Waiting for admin reply...</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${not empty fb.repliedAt}">
                                        <fmt:formatDate value="${fb.repliedAt}" pattern="dd/MM/yyyy HH:mm"/>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:if>

            <h2 class="section-title">📞 Get in touch directly</h2>
            <div class="contact-info">
                <div class="info-card">
                    <i class="fa fa-envelope"></i>
                    <h3>Email</h3>
                    <p>bopham935@gmail.com</p>
                </div>
                <div class="info-card">
                    <i class="fa fa-phone"></i>
                    <h3>Hotline</h3>
                    <p>+84 383312321</p>
                </div>
                <div class="info-card">
                    <i class="fa fa-map-marker-alt"></i>
                    <h3>Address</h3>
                    <p>123 Cai Rang, Can Tho, Vietnam</p>
                </div>
            </div>

            <div class="map-container">
                <iframe 
                    src="https://www.google.com/maps/embed?pb=!1m18!1m12!1m3!1d3723.789301935032!2d105.807744!3d21.037721!2m3!1f0!2f0!3f0!3m2!1i1024!2i768!4f13.1!3m3!1m2!1s0x3135ab6d9db5d0a3%3A0x12fcd7dfd73f1e4a!2zMTIzIE5ndXnhu4VuIFRy4bqhaSwgVGhhbmggWcOqLCBIw6AgTuG7mWksIFZpZXRuYW0!5e0!3m2!1sen!2s!4v1702033012345"
                    width="100%" height="350" style="border:0;" allowfullscreen="" loading="lazy">
                </iframe>
            </div>
        </main>

        <jsp:include page="footer.jsp"/>

        <script src="https://kit.fontawesome.com/a076d05399.js" crossorigin="anonymous"></script>
    </body>
</html>

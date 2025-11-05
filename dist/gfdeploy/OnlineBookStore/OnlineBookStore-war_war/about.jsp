<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>About Us | BookStore</title>
        <link rel="stylesheet" href="assets/css/style.css">
    </head>

    <body>
        <jsp:include page="header.jsp" />

        <section class="about-hero">
            <h1>About BookStore</h1>
        </section>

        <section class="about-container">
            <div class="about-image">
                <img src="assets/images/about1.jpg" alt="BookStore">
            </div>
            <div class="about-text">
                <h2>Our Story</h2>
                <p>
                    Founded with a passion for stories and knowledge, <strong>BookStore</strong> has been 
                    a trusted destination for book lovers across the world. From timeless classics 
                    to the latest bestsellers, we bring readers closer to the stories that inspire, 
                    educate, and entertain.
                </p>
                <p>
                    Our team is made up of book enthusiasts, curators, and tech experts who share one goal — 
                    to make discovering and owning great books easier and more enjoyable than ever before.
                </p>
                <p>
                    Whether you visit our stores or browse online, we’re committed to offering 
                    a delightful experience filled with inspiration, community, and the joy of reading.
                </p>
            </div>
        </section>

        <section class="values-section">
            <h2>Our Core Values</h2>
            <div class="values-grid">
                <div class="value-card">
                    <h3>📚 Passion for Reading</h3>
                    <p>We believe books can change lives. Every recommendation we make comes from a love of literature and discovery.</p>
                </div>
                <div class="value-card">
                    <h3>🤝 Customer First</h3>
                    <p>Your satisfaction drives everything we do — from our curated selections to our responsive customer support.</p>
                </div>
                <div class="value-card">
                    <h3>🌍 Accessibility</h3>
                    <p>We strive to make books accessible to everyone, everywhere — online and offline, across all genres and languages.</p>
                </div>
                <div class="value-card">
                    <h3>💡 Innovation</h3>
                    <p>From AI-powered suggestions to seamless delivery, we combine technology and passion to enhance your reading journey.</p>
                </div>
            </div>
        </section>

        <section class="queries_section">
            <h2>Have Any Questions?</h2>
            <p>
                We’re always happy to hear from you! Whether it’s a query, feedback, or partnership request, 
                our dedicated support team is ready to assist you 24/7.
            </p>
            <a href="feedback.jsp" class="btn red">Contact Us</a>
        </section>

        <jsp:include page="footer.jsp" />
    </body>
</html>

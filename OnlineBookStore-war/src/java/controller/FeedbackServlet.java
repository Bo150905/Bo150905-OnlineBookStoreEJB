package controller;

import bean.FeedbackFacade;
import entities.Feedback;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet("/feedback")
public class FeedbackServlet extends HttpServlet {

    @EJB
    private FeedbackFacade feedbackFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Users user = (Users) (session != null ? session.getAttribute("user") : null);

        List<Feedback> feedbacks = null;

        if (user != null) {
            feedbacks = feedbackFacade.findByUserId(user.getUserId());
        }

        request.setAttribute("feedbacks", feedbacks);

        if (session != null && session.getAttribute("msg") != null) {
            request.setAttribute("msg", session.getAttribute("msg"));
            session.removeAttribute("msg");
        }

        RequestDispatcher rd = request.getRequestDispatcher("feedback.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Users user = (Users) session.getAttribute("user");

        if (user == null) {
            session.setAttribute("msg", "⚠️ Please log in to send feedback!");
            response.sendRedirect("feedback");
            return;
        }

        String message = request.getParameter("message");

        if (message == null || message.trim().isEmpty()) {
            session.setAttribute("msg", "⚠️ Message cannot be empty!");
            response.sendRedirect("feedback");
            return;
        }

        Feedback fb = new Feedback();
        fb.setUserId(user.getUserId());
        fb.setName(user.getFullName() != null ? user.getFullName() : user.getUsername());
        fb.setEmail(user.getEmail());
        fb.setMessage(message.trim());
        fb.setStatus("pending");
        fb.setCreatedAt(new Date());

        feedbackFacade.create(fb);

        session.setAttribute("msg", "✅ Thank you, " + user.getUsername() + "! Your feedback has been sent.");
        response.sendRedirect("feedback");
    }
}

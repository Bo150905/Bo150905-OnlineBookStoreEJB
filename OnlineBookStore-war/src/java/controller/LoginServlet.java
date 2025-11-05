package controller;

import bean.UsersFacade;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @EJB
    private UsersFacade usersFacade;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String identifier = request.getParameter("identifier");
        String password = request.getParameter("password");

        if (identifier == null || identifier.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Email/Phone and Password are required!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        Users user = usersFacade.findByEmailOrPhone(identifier);

        if (user == null || !user.getPassword().equals(password)) {
            request.setAttribute("error", "Invalid email/phone or password!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", user);
        session.setAttribute("role", user.getRole());

        if ("admin".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin/admin-dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/home");
        }
    }
}

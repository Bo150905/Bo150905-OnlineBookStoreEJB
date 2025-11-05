package controller;

import bean.UsersFacade;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.regex.Pattern;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    @EJB
    private UsersFacade usersFacade;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String cpassword = request.getParameter("cpassword");

        if (isEmpty(fullName) || isEmpty(email) || isEmpty(phone) ||
            isEmpty(address) || isEmpty(username) || isEmpty(password) || isEmpty(cpassword)) {
            request.setAttribute("error", "⚠️ All fields are required.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (username.contains(" ")) {
            request.setAttribute("error", "⚠️ Username cannot contain spaces.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (username.matches("^\\d+$")) {
            request.setAttribute("error", "⚠️ Username cannot be only numbers.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!username.matches("^[A-Za-z0-9_]+$")) {
            request.setAttribute("error", "⚠️ Username can only contain letters, numbers, and underscores (_).");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!Pattern.matches("^[\\w\\.-]+@[\\w\\.-]+\\.[a-zA-Z]{2,}$", email)) {
            request.setAttribute("error", "📧 Invalid email format.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!Pattern.matches("^0\\d{8,11}$", phone)) {
            request.setAttribute("error", "📱 Phone number must start with 0 and contain 9–12 digits.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (password.length() < 6 || !Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d).+$", password)) {
            request.setAttribute("error", "🔒 Password must be at least 6 characters and include letters & numbers.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (!password.equals(cpassword)) {
            request.setAttribute("error", "❌ Passwords do not match.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (usersFacade.existsByEmail(email)) {
            request.setAttribute("error", "⚠️ Email is already registered.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        if (usersFacade.existsByUsername(username)) {
            request.setAttribute("error", "⚠️ Username is already taken. Please choose another one.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        Users user = new Users();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole("customer");
        user.setStatus(true);
        user.setCreatedAt(new Date());

        usersFacade.create(user);
        response.sendRedirect("login.jsp");
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}

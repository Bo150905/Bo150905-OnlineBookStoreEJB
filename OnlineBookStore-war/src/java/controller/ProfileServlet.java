package controller;

import bean.UsersFacade;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@WebServlet(name = "ProfileServlet", urlPatterns = {"/profile"})
@MultipartConfig
public class ProfileServlet extends HttpServlet {

    @EJB
    private UsersFacade usersFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Users user = (Users) session.getAttribute("user");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");

        if (fullName == null || fullName.isBlank() ||
            email == null || email.isBlank() ||
            phone == null || phone.isBlank() ||
            address == null || address.isBlank()) {
            request.setAttribute("error", "All fields are required!");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            request.setAttribute("error", "Invalid email format!");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
            return;
        }

        if (!phone.matches("^0\\d{8,11}$")) {
            request.setAttribute("error", "Phone number must start with 0 and contain 9-12 digits!");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
            return;
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);

        Part filePart = request.getPart("avatar");
        if (filePart != null && filePart.getSize() > 0) {
            String projectDir = System.getProperty("user.dir");
            String uploadPath = projectDir + File.separator + "OnlineBookStore-war"
                    + File.separator + "web" + File.separator + "assets" + File.separator + "avatars";

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String fileName = filePart.getSubmittedFileName();

            File file = new File(uploadDir, fileName);
            Files.copy(filePart.getInputStream(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);

            user.setAvatar(fileName);
        }

        usersFacade.edit(user);
        session.setAttribute("user", user);

        request.setAttribute("message", "Profile updated successfully!");
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }
}

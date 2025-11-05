package controller.admin;

import bean.UsersFacade;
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
import java.util.List;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    @EJB
    private UsersFacade usersFacade;

    private static final int RECORDS_PER_PAGE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");

        if (role == null || !"admin".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");

        if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Users u = usersFacade.find(id);
                if (u != null) {
                    usersFacade.remove(u);
                }
            } catch (NumberFormatException e) {
            }
            response.sendRedirect(request.getContextPath() + "/admin/users");
            return;
        }

        int page = 1;
        if (request.getParameter("page") != null) {
            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        List<Users> list;
        int totalRecords;

        if (keyword != null && !keyword.trim().isEmpty()) {
            list = usersFacade.searchByKeywordPaged(keyword.trim(), (page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = usersFacade.countByKeyword(keyword.trim());
            request.setAttribute("keyword", keyword);
        } else {
            list = usersFacade.findRange((page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = usersFacade.count();
        }

        int totalPages = (int) Math.ceil((double) totalRecords / RECORDS_PER_PAGE);

        request.setAttribute("users", list);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-users.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("update".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Users u = usersFacade.find(id);

                if (u != null) {
                    u.setUsername(request.getParameter("username"));
                    u.setFullName(request.getParameter("fullName"));
                    u.setEmail(request.getParameter("email"));
                    u.setRole(request.getParameter("role"));
                    u.setStatus(request.getParameter("status") != null);

                    String password = request.getParameter("password");
                    if (password != null && !password.trim().isEmpty()) {
                        u.setPassword(password);
                    }

                    usersFacade.edit(u);
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}

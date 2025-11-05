package controller.admin;

import bean.CategoriesFacade;
import bean.BooksFacade;
import entities.Categories;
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

@WebServlet("/admin/categories")
public class AdminCategoriesServlet extends HttpServlet {

    @EJB
    private CategoriesFacade categoriesFacade;

    @EJB
    private BooksFacade booksFacade;

    private static final int RECORDS_PER_PAGE = 5;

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

        if ("delete".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Categories c = categoriesFacade.find(id);

            if (c != null) {
                long bookCount = booksFacade.countByCategory(id);
                if (bookCount > 0) {
                    request.setAttribute("error",
                            "❌ Cannot delete this category because it still contains " + bookCount + " book(s).");
                } else {
                    categoriesFacade.remove(c);
                    request.setAttribute("success", "✅ Category deleted successfully!");
                }
            }
        }

        if ("edit".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Categories c = categoriesFacade.find(id);
            request.setAttribute("category", c);
        }

        int page = 1;
        if (request.getParameter("page") != null) {
            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        String keyword = request.getParameter("keyword");
        List<Categories> list;
        int totalRecords;

        if (keyword != null && !keyword.trim().isEmpty()) {
            list = categoriesFacade.searchByNamePaged(keyword.trim(),
                    (page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = categoriesFacade.countByName(keyword.trim());
            request.setAttribute("keyword", keyword);
        } else {
            list = categoriesFacade.findRange((page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = categoriesFacade.count();
        }

        int totalPages = (int) Math.ceil((double) totalRecords / RECORDS_PER_PAGE);

        request.setAttribute("categories", list);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-categories.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idStr = request.getParameter("id");
        String name = request.getParameter("name");

        Categories c;
        if (idStr == null || idStr.isEmpty()) {
            c = new Categories();
        } else {
            c = categoriesFacade.find(Integer.valueOf(idStr));
        }

        c.setName(name);

        if (c.getCategoryId() == null) {
            categoriesFacade.create(c);
        } else {
            categoriesFacade.edit(c);
        }

        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }
}

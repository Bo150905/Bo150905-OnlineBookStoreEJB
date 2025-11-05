package controller.admin;

import bean.BooksFacade;
import bean.UsersFacade;
import bean.WishlistFacade;
import entities.Wishlist;
import entities.Users;
import entities.Books;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/admin/wishlist")
public class AdminWishlistServlet extends HttpServlet {

    @EJB
    private WishlistFacade wishlistFacade;

    @EJB
    private UsersFacade usersFacade;

    @EJB
    private BooksFacade booksFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        if (role == null || !"admin".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int page = 1;
        int pageSize = 10;
        try {
            if (request.getParameter("page") != null) {
                page = Integer.parseInt(request.getParameter("page"));
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        String keyword = request.getParameter("keyword");
        List<Wishlist> list;

        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            list = wishlistFacade.findAll().stream()
                    .filter(w -> (w.getUserId() != null && w.getUserId().getUsername().toLowerCase().contains(kw))
                    || (w.getBookId() != null && w.getBookId().getTitle().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());
        } else {
            list = wishlistFacade.findAll();
        }

        int totalItems = list.size();
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);
        if (fromIndex > toIndex) {
            fromIndex = 0;
            page = 1;
        }
        List<Wishlist> paginatedList = list.subList(fromIndex, toIndex);

        request.setAttribute("wishlist", paginatedList);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("keyword", keyword);

        request.getRequestDispatcher("/admin/admin-wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/wishlist");
    }
}

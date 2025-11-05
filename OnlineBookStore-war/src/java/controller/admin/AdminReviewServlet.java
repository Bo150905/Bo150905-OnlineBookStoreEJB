package controller.admin;

import bean.ReviewsFacade;
import bean.UsersFacade;
import bean.BooksFacade;
import entities.Reviews;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/admin/reviews")
public class AdminReviewServlet extends HttpServlet {

    @EJB
    private ReviewsFacade reviewsFacade;

    @EJB
    private UsersFacade usersFacade;

    @EJB
    private BooksFacade booksFacade;

    private static final Map<Integer, String> adminReplies = new HashMap<>();

    private static final int PAGE_SIZE = 10;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        if (role == null || !"admin".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        List<Reviews> list = reviewsFacade.findAll();

        String keyword = request.getParameter("keyword");
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            list = list.stream()
                    .filter(r -> (r.getUserId() != null && r.getUserId().getEmail().toLowerCase().contains(kw))
                    || (r.getBookId() != null && r.getBookId().getTitle().toLowerCase().contains(kw))
                    || (r.getComment() != null && r.getComment().toLowerCase().contains(kw))
                    || String.valueOf(r.getReviewId()).contains(kw))
                    .collect(Collectors.toList());
        }

        int currentPage = 1;
        int totalPages = (int) Math.ceil((double) list.size() / PAGE_SIZE);
        String pageParam = request.getParameter("page");
        if (pageParam != null) {
            try {
                currentPage = Integer.parseInt(pageParam);
                if (currentPage < 1) {
                    currentPage = 1;
                }
                if (currentPage > totalPages && totalPages > 0) {
                    currentPage = totalPages;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        int start = (currentPage - 1) * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, list.size());
        List<Reviews> pageList = (start < end) ? list.subList(start, end) : Collections.emptyList();

        request.setAttribute("reviews", pageList);
        request.setAttribute("users", usersFacade.findAll());
        request.setAttribute("books", booksFacade.findAll());
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("replies", adminReplies);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-review.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String role = (String) session.getAttribute("role");
        if (role == null || !"admin".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String action = request.getParameter("action");

        if ("reply".equals(action)) {
            try {
                int reviewId = Integer.parseInt(request.getParameter("id"));
                String replyText = request.getParameter("replyText");

                if (replyText != null && !replyText.trim().isEmpty()) {
                    adminReplies.put(reviewId, replyText.trim());
                }
            } catch (NumberFormatException ignored) {
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/reviews");
    }
}

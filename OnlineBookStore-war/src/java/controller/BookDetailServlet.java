package controller;

import bean.BooksFacade;
import bean.ReviewsFacade;
import entities.Books;
import entities.Reviews;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@WebServlet("/bookDetail")
public class BookDetailServlet extends HttpServlet {

    @EJB
    private BooksFacade booksFacade;

    @EJB
    private ReviewsFacade reviewsFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");
        Books book = null;
        List<Reviews> allReviews = null;

        if (idParam != null) {
            try {
                int id = Integer.parseInt(idParam);
                book = booksFacade.find(id);

                if (book != null) {
                    allReviews = reviewsFacade.findByBookId(id);
                }

            } catch (NumberFormatException e) {
                book = null;
            }
        }

        Map<Integer, List<Reviews>> repliesMap = new HashMap<>();
        List<Reviews> topLevelReviews = new ArrayList<>();

        if (allReviews != null) {
            for (Reviews r : allReviews) {
                Integer parentId = extractParentId(r.getComment());
                if (parentId == null) {
                    topLevelReviews.add(r);
                } else {
                    repliesMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(r);
                }
            }
        }

        topLevelReviews.sort(Comparator.comparing(Reviews::getCreatedAt).reversed());

        request.setAttribute("book", book);
        request.setAttribute("topLevelReviews", topLevelReviews);
        request.setAttribute("repliesMap", repliesMap);

        RequestDispatcher rd = request.getRequestDispatcher("bookDetail.jsp");
        rd.forward(request, response);
    }

    private Integer extractParentId(String comment) {
        if (comment == null) return null;
        try {
            if (comment.startsWith("@reply:")) {
                String idStr = comment.substring(7).split(" ")[0].trim();
                return Integer.valueOf(idStr);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
}

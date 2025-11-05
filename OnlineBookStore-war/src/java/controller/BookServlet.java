package controller;

import bean.BooksFacade;
import bean.CategoriesFacade;
import bean.AuthorsFacade;
import entities.Books;
import entities.Categories;
import entities.Authors;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet(name = "BookServlet", urlPatterns = {"/books", "/home", "/index"})
public class BookServlet extends HttpServlet {

    @EJB
    private BooksFacade booksFacade;

    @EJB
    private CategoriesFacade categoriesFacade;

    @EJB
    private AuthorsFacade authorsFacade;

    private static final int BOOKS_PER_PAGE = 12;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String keyword = request.getParameter("keyword");
        String categoryIdParam = request.getParameter("categoryId");
        String authorIdParam = request.getParameter("authorId");
        String minPriceParam = request.getParameter("minPrice");
        String maxPriceParam = request.getParameter("maxPrice");
        String pageParam = request.getParameter("page");

        List<Books> books = booksFacade.findAll();

        try {
            Integer categoryId = (categoryIdParam != null && !categoryIdParam.isEmpty())
                    ? Integer.valueOf(categoryIdParam) : null;
            Integer authorId = (authorIdParam != null && !authorIdParam.isEmpty())
                    ? Integer.valueOf(authorIdParam) : null;
            Double minPrice = (minPriceParam != null && !minPriceParam.isEmpty())
                    ? Double.valueOf(minPriceParam) : null;
            Double maxPrice;
            maxPrice = (maxPriceParam != null && !maxPriceParam.isEmpty())
                    ? Double.valueOf(maxPriceParam) : null;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.toLowerCase();
                books = books.stream()
                        .filter(b -> b.getTitle().toLowerCase().contains(kw))
                        .collect(Collectors.toList());
            }

            if (categoryId != null) {
                books = books.stream()
                        .filter(b -> b.getCategoryId() != null
                        && b.getCategoryId().getCategoryId().equals(categoryId))
                        .collect(Collectors.toList());
            }

            if (authorId != null) {
                books = books.stream()
                        .filter(b -> b.getAuthorId() != null
                        && b.getAuthorId().getAuthorId().equals(authorId))
                        .collect(Collectors.toList());
            }

            if (minPrice != null) {
                books = books.stream()
                        .filter(b -> b.getPrice() != null && b.getPrice().compareTo(BigDecimal.valueOf(minPrice)) >= 0)
                        .collect(Collectors.toList());
            }

            if (maxPrice != null) {
                books = books.stream()
                        .filter(b -> b.getPrice() != null && b.getPrice().compareTo(BigDecimal.valueOf(maxPrice)) <= 0)
                        .collect(Collectors.toList());
            }

        } catch (NumberFormatException e) {
        }

        int currentPage = 1;
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                currentPage = Integer.parseInt(pageParam);
            } catch (NumberFormatException ignored) {
            }
        }

        int totalBooks = books.size();
        int totalPages = (int) Math.ceil((double) totalBooks / BOOKS_PER_PAGE);

        int startIndex = (currentPage - 1) * BOOKS_PER_PAGE;
        int endIndex = Math.min(startIndex + BOOKS_PER_PAGE, totalBooks);
        List<Books> paginatedBooks = books.subList(startIndex, endIndex);

        request.setAttribute("books", paginatedBooks);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryIdParam);
        request.setAttribute("authorId", authorIdParam);
        request.setAttribute("minPrice", minPriceParam);
        request.setAttribute("maxPrice", maxPriceParam);

        List<Categories> categories = categoriesFacade.findAll();
        List<Authors> authors = authorsFacade.findAll();
        request.setAttribute("categories", categories);
        request.setAttribute("authors", authors);

        String servletPath = request.getServletPath();
        if ("/books".equals(servletPath)) {
            request.getRequestDispatcher("/books.jsp").forward(request, response);
        } else {
            List<Books> allBooks = booksFacade.findAll();
            List<Books> featuredBooks = allBooks.size() > 10 ? allBooks.subList(0, 10) : allBooks;
            request.setAttribute("featuredBooks", featuredBooks);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
}

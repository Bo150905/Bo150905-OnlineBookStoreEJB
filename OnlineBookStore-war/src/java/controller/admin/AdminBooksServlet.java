package controller.admin;

import bean.BooksFacade;
import bean.CategoriesFacade;
import bean.AuthorsFacade;
import entities.Books;
import entities.Categories;
import entities.Authors;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

@WebServlet("/admin/books")
@MultipartConfig
public class AdminBooksServlet extends HttpServlet {

    @EJB
    private BooksFacade booksFacade;

    @EJB
    private CategoriesFacade categoriesFacade;

    @EJB
    private AuthorsFacade authorsFacade;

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

        String action = request.getParameter("action");

        try {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Books book = booksFacade.find(id);
                if (book != null) {
                    booksFacade.remove(book);
                }
                response.sendRedirect(request.getContextPath() + "/admin/books");
                return;
            } else if ("edit".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Books book = booksFacade.find(id);
                request.setAttribute("book", book);
            }
        } catch (IOException | NumberFormatException ignored) {}

        String keyword = request.getParameter("keyword");
        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException ignored) {}

        int totalBooks;
        List<Books> books;

        if (keyword != null && !keyword.trim().isEmpty()) {
            books = booksFacade.searchBooks(keyword, page, PAGE_SIZE);
            totalBooks = booksFacade.countSearchBooks(keyword);
        } else {
            int start = (page - 1) * PAGE_SIZE;
            books = booksFacade.findRange(new int[]{start, start + PAGE_SIZE});
            totalBooks = booksFacade.count();
        }

        int totalPages = (int) Math.ceil((double) totalBooks / PAGE_SIZE);

        request.setAttribute("books", books);
        request.setAttribute("authors", authorsFacade.findAll());
        request.setAttribute("categories", categoriesFacade.findAll());
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("keyword", keyword);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-books.jsp");
        rd.forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String idStr = request.getParameter("id");
        String title = request.getParameter("title");
        String authorIdStr = request.getParameter("authorId");
        String description = request.getParameter("description");
        String priceStr = request.getParameter("price");
        String stockStr = request.getParameter("stock");
        String categoryIdStr = request.getParameter("categoryId");

        String errorMessage = null;
        BigDecimal price = BigDecimal.ZERO;
        int stock = 0;

        try {
            if (priceStr != null && !priceStr.isEmpty()) {
                price = new BigDecimal(priceStr);
                if (price.compareTo(BigDecimal.ZERO) < 0) {
                    errorMessage = "Price cannot be negative.";
                }
            }
            if (stockStr != null && !stockStr.isEmpty()) {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    errorMessage = "Stock cannot be negative.";
                }
            }
        } catch (NumberFormatException e) {
            errorMessage = "Invalid number format for price or stock.";
        }

        if (title == null || title.trim().isEmpty()) {
            errorMessage = "Title cannot be empty.";
        } else if (authorIdStr == null || authorIdStr.trim().isEmpty()) {
            errorMessage = "Please select an author.";
        } else if (categoryIdStr == null || categoryIdStr.trim().isEmpty()) {
            errorMessage = "Please select a category.";
        } else if (description == null || description.trim().isEmpty()) {
            errorMessage = "Description cannot be empty.";
        }

        if (errorMessage != null) {
            request.setAttribute("errorMessage", errorMessage);
            request.setAttribute("categories", categoriesFacade.findAll());
            request.setAttribute("authors", authorsFacade.findAll());
            request.setAttribute("books", booksFacade.findAll());
            RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-books.jsp");
            rd.forward(request, response);
            return;
        }

        Books book;
        boolean isNew = (idStr == null || idStr.isEmpty());

        if (isNew) {
            book = new Books();
            book.setCreatedAt(new Date());
        } else {
            int id = Integer.parseInt(idStr);
            book = booksFacade.find(id);
            if (book == null) {
                response.sendRedirect(request.getContextPath() + "/admin/books");
                return;
            }
        }

        book.setTitle(title.trim());
        book.setDescription(description.trim());
        book.setPrice(price);
        book.setStock(stock);

        Categories category = categoriesFacade.find(Integer.valueOf(categoryIdStr));
        Authors author = authorsFacade.find(Integer.valueOf(authorIdStr));

        book.setCategoryId(category);
        book.setAuthorId(author);
        book.setAuthor(author.getName());

        Part filePart = request.getPart("coverImage");
        if (filePart != null && filePart.getSize() > 0) {
            String fileName = System.currentTimeMillis() + "_" +
                    Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String uploadDir = getServletContext().getRealPath("/assets/images");

            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            try (InputStream input = filePart.getInputStream()) {
                Files.copy(input, Paths.get(uploadDir, fileName), StandardCopyOption.REPLACE_EXISTING);
            }

            book.setCoverImage(fileName);
        } else if (book.getCoverImage() == null || book.getCoverImage().isEmpty()) {
            book.setCoverImage("default.jpg");
        }

        if (book.getCreatedAt() == null) {
            book.setCreatedAt(new Date());
        }

        try {
            if (isNew) {
                booksFacade.create(book);
            } else {
                booksFacade.edit(book);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException("Error saving book: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/books");
    }
}
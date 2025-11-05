package controller.admin;

import bean.AuthorsFacade;
import bean.BooksFacade;
import entities.Authors;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

@WebServlet("/admin/authors")
@MultipartConfig
public class AdminAuthorsServlet extends HttpServlet {

    @EJB
    private AuthorsFacade authorsFacade;

    @EJB
    private BooksFacade booksFacade;

    private static final int RECORDS_PER_PAGE = 5;
    private static final String UPLOAD_DIR = "assets/avatars";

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
            int id = Integer.parseInt(request.getParameter("id"));
            Authors a = authorsFacade.find(id);
            if (a != null) {
                long bookCount = booksFacade.countByAuthor(id);
                if (bookCount > 0) {
                    session.setAttribute("errorMessage",
                            "❌ Cannot delete author because they still have " + bookCount + " book(s) linked!");
                } else {
                    authorsFacade.remove(a);
                    session.setAttribute("successMessage", "✅ Author deleted successfully!");
                }
            } else {
                session.setAttribute("errorMessage", "❌ Author not found!");
            }
            response.sendRedirect(request.getContextPath() + "/admin/authors");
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

        List<Authors> authors;
        int totalRecords;
        if (keyword != null && !keyword.trim().isEmpty()) {
            authors = authorsFacade.searchByNamePaged(keyword, (page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = authorsFacade.countByName(keyword);
            request.setAttribute("keyword", keyword);
        } else {
            authors = authorsFacade.findRange((page - 1) * RECORDS_PER_PAGE, RECORDS_PER_PAGE);
            totalRecords = authorsFacade.count();
        }

        int totalPages = (int) Math.ceil((double) totalRecords / RECORDS_PER_PAGE);
        request.setAttribute("authors", authors);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-authors.jsp");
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

        request.setCharacterEncoding("UTF-8");
        String idStr = request.getParameter("id");
        String name = request.getParameter("name");
        String biography = request.getParameter("biography");
        Part photoPart = request.getPart("photo");

        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        Files.createDirectories(Paths.get(uploadPath));

        String photoFile = null;
        if (photoPart != null && photoPart.getSize() > 0) {
            photoFile = System.currentTimeMillis() + "_" + Paths.get(photoPart.getSubmittedFileName()).getFileName();
            photoPart.write(uploadPath + File.separator + photoFile);
        }

        try {
            if (idStr != null && !idStr.isEmpty()) {
                Authors author = authorsFacade.find(Integer.valueOf(idStr));
                if (author != null) {
                    author.setName(name);
                    author.setBiography(biography);
                    if (photoFile != null && !photoFile.isEmpty()) {
                        author.setPhoto(photoFile);
                    }
                    authorsFacade.edit(author);
                    session.setAttribute("successMessage", "✅ Author updated successfully!");
                } else {
                    session.setAttribute("errorMessage", "❌ Author not found!");
                }
            } else {
                Authors author = new Authors();
                author.setName(name);
                author.setBiography(biography);
                author.setPhoto(photoFile);
                author.setCreatedAt(new java.util.Date());
                authorsFacade.create(author);
                session.setAttribute("successMessage", "✅ New author added successfully!");
            }
        } catch (Exception e) {
            session.setAttribute("errorMessage", "❌ Error: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/authors");
    }
}

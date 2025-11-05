package controller;

import bean.WishlistFacade;
import bean.BooksFacade;
import entities.Users;
import entities.Wishlist;
import entities.Books;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {

    @EJB
    private WishlistFacade wishlistFacade;

    @EJB
    private BooksFacade booksFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Users user = (Users) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if ("delete".equals(action)) {
            String id = request.getParameter("id");
            if (id != null) {
                Wishlist w = wishlistFacade.find(Integer.valueOf(id));
                if (w != null && w.getUserId().getUserId().equals(user.getUserId())) {
                    wishlistFacade.remove(w);
                }
            }
            updateWishlistSize(session, user);
            response.sendRedirect("wishlist");
            return;
        }

        List<Wishlist> wishlist = wishlistFacade.findByUser(user.getUserId());
        request.setAttribute("wishlist", wishlist);

        updateWishlistSize(session, user);

        request.getRequestDispatcher("/wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Users user = (Users) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        String bookId = request.getParameter("bookId");

        if ("add".equals(action) && bookId != null) {
            Books book = booksFacade.find(Integer.valueOf(bookId));

            if (book != null) {
                if (!wishlistFacade.exists(user.getUserId(), book.getBookId())) {
                    Wishlist w = new Wishlist();
                    w.setUserId(user);
                    w.setBookId(book);
                    w.setCreatedAt(new Date());
                    wishlistFacade.create(w);
                }
            }
        }
        else if ("remove".equals(action) && bookId != null) {
        Books book = booksFacade.find(Integer.valueOf(bookId));
        if (book != null) {
            Wishlist w = wishlistFacade.findByUserAndBook(user.getUserId(), book.getBookId());
            if (w != null) {
                wishlistFacade.remove(w);
            }
        }
    }
        updateWishlistSize(session, user);
        response.sendRedirect("wishlist");
    }

    private void updateWishlistSize(HttpSession session, Users user) {
        List<Wishlist> wishlist = wishlistFacade.findByUser(user.getUserId());
        session.setAttribute("wishlistSize", wishlist != null ? wishlist.size() : 0);
    }
}

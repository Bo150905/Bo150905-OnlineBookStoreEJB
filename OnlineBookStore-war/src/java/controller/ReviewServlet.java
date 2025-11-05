package controller;

import bean.ReviewsFacade;
import bean.BooksFacade;
import entities.Reviews;
import entities.Books;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/review")
public class ReviewServlet extends HttpServlet {

    @EJB
    private ReviewsFacade reviewsFacade;

    @EJB
    private BooksFacade booksFacade;

    private static final List<String> BAD_WORDS = Arrays.asList(
            "đm", "dm", "dmm", "đmm", "địt", "dit", "buồi", "buoi", "lồn", "lon", "cặc", "cac","cc",
            "cmm", "cl", "vl", "vkl", "ml", "đéo", "deo", "đếch", "dech", "đếk", "dek",
            "mẹ mày", "me may", "bố mày", "bo may", "con mẹ", "con me", "mất dạy", "mat day",
            "vô học", "vo hoc", "óc chó", "oc cho", "chó", "cho", "ngu", "nguu", "ngu ngốc",
            "thằng ngu", "thang ngu", "thằng điên", "thang dien", "đồ điên", "do dien",
            "láo", "lao", "láo toét", "lao toet", "bố láo", "bo lao", "đĩ", "di", "con đĩ",
            "con di", "điếm", "diem", "chơi chó", "choi cho", "mẹ kiếp", "me kiep", "bố đời",
            "bo doi", "thằng khốn", "thang khon", "khốn", "khon", "khốn nạn", "khon nan",
            "cút", "cut", "thằng ranh", "thang ranh", "thằng mất dạy", "thang mat day",
            "vô liêm sỉ", "vo liem si", "đểu", "deu", "hâm", "ham", "bựa", "bua", "dơ", "do",
            "fuck", "fuk", "fck", "f*ck", "shit", "bitch", "slut", "whore", "pussy",
            "asshole", "dumbass", "retard", "moron", "idiot", "bastard", "loser", "jerk",
            "sucker", "crap", "damn", "hell", "motherfucker", "dick", "cock", "boobs", "tits",
            "wtf", "stupid", "screw you", "shut up", "gay", "faggot", "hoe", "nigger", "cunt",
            "balls", "douche", "bullshit", "trash", "kill yourself", "die", "retarded"
    );

    private boolean containsBadWord(String text) {
        if (text == null) {
            return false;
        }
        String lower = text.toLowerCase();
        for (String word : BAD_WORDS) {
            if (lower.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private void prepareBookDetailData(HttpServletRequest request, int bookId) {
        List<Reviews> allReviews = reviewsFacade.findByBookId(bookId);

        List<Reviews> topLevelReviews = allReviews.stream()
                .filter(r -> !r.getComment().startsWith("@reply:"))
                .collect(Collectors.toList());

        Map<Integer, List<Reviews>> repliesMap = new HashMap<>();
        for (Reviews r : allReviews) {
            if (r.getComment().startsWith("@reply:")) {
                try {
                    int parentId = Integer.parseInt(r.getComment().split(" ")[0].substring(7));
                    repliesMap.computeIfAbsent(parentId, k -> new ArrayList<>()).add(r);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        request.setAttribute("topLevelReviews", topLevelReviews);
        request.setAttribute("repliesMap", repliesMap);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        Users user = (Users) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            switch (action) {
                case "add":
                    addReview(request, response, user);
                    break;
                case "reply":
                    addReply(request, response, user);
                    break;
                case "edit":
                    editReview(request, response, user);
                    break;
                case "delete":
                    deleteReview(request, response, user);
                    break;
                default:
                    response.sendRedirect("error.jsp");
            }
        } catch (ServletException | IOException e) {
            response.sendRedirect("error.jsp");
        }
    }

    private void addReview(HttpServletRequest request, HttpServletResponse response, Users user)
            throws IOException, ServletException {
        int bookId = Integer.parseInt(request.getParameter("bookId"));
        String comment = request.getParameter("comment");
        String ratingStr = request.getParameter("rating");
        Books book = booksFacade.find(bookId);

        if (book == null) {
            response.sendRedirect("error.jsp");
            return;
        }

        request.setAttribute("book", book);

        if (containsBadWord(comment)) {
            request.setAttribute("error", "⚠️ Your review contains inappropriate language!");
            request.setAttribute("oldComment", comment);
            prepareBookDetailData(request, bookId);
            request.getRequestDispatcher("bookDetail.jsp").forward(request, response);
            return;
        }

        if (ratingStr == null || ratingStr.equals("0")) {
            request.setAttribute("error", "⚠️ Please select a star rating before submitting!");
            request.setAttribute("oldComment", comment);
            prepareBookDetailData(request, bookId);
            request.getRequestDispatcher("bookDetail.jsp").forward(request, response);
            return;
        }

        short rating = Short.parseShort(ratingStr);

        Reviews review = new Reviews();
        review.setBookId(book);
        review.setUserId(user);
        review.setComment(comment);
        review.setRating(rating);
        review.setCreatedAt(new Date());

        reviewsFacade.create(review);
        response.sendRedirect("bookDetail?id=" + bookId);
    }

    private void addReply(HttpServletRequest request, HttpServletResponse response, Users user)
            throws IOException, ServletException {
        int bookId = Integer.parseInt(request.getParameter("bookId"));
        int parentId = Integer.parseInt(request.getParameter("parentId"));
        String replyText = request.getParameter("replyText");

        Books book = booksFacade.find(bookId);
        Reviews parent = reviewsFacade.find(parentId);

        if (book == null || parent == null) {
            response.sendRedirect("error.jsp");
            return;
        }

        request.setAttribute("book", book);

        if (containsBadWord(replyText)) {
            request.setAttribute("error", "⚠️ Your reply contains inappropriate language!");
            request.setAttribute("oldReply", replyText);
            prepareBookDetailData(request, bookId);
            request.getRequestDispatcher("bookDetail.jsp").forward(request, response);
            return;
        }

        Reviews reply = new Reviews();
        reply.setBookId(book);
        reply.setUserId(user);
        reply.setRating((short) 1);
        reply.setComment("@reply:" + parentId + " " + replyText);
        reply.setCreatedAt(new Date());

        reviewsFacade.create(reply);
        response.sendRedirect("bookDetail?id=" + bookId);
    }

    private void editReview(HttpServletRequest request, HttpServletResponse response, Users user)
            throws IOException, ServletException {
        int reviewId = Integer.parseInt(request.getParameter("id"));
        String newComment = request.getParameter("comment");

        Reviews review = reviewsFacade.find(reviewId);
        if (review == null) {
            response.sendRedirect("error.jsp");
            return;
        }

        Books book = review.getBookId();
        request.setAttribute("book", book);

        if (!review.getUserId().getUserId().equals(user.getUserId())) {
            response.sendRedirect("error.jsp");
            return;
        }

        if (containsBadWord(newComment)) {
            request.setAttribute("error", "⚠️ Your edited comment contains inappropriate language!");
            request.setAttribute("oldComment", newComment);
            prepareBookDetailData(request, book.getBookId());
            request.getRequestDispatcher("bookDetail.jsp").forward(request, response);
            return;
        }

        review.setComment(newComment);
        reviewsFacade.edit(review);
        response.sendRedirect("bookDetail?id=" + book.getBookId());
    }

    private void deleteReview(HttpServletRequest request, HttpServletResponse response, Users user)
            throws IOException {
        int reviewId = Integer.parseInt(request.getParameter("id"));
        Reviews review = reviewsFacade.find(reviewId);

        if (review == null) {
            response.sendRedirect("error.jsp");
            return;
        }

        boolean isOwner = review.getUserId().getUserId().equals(user.getUserId());
        boolean isAdmin = user.getRole() != null && user.getRole().equalsIgnoreCase("admin");

        if (!isOwner && !isAdmin) {
            response.sendRedirect("error.jsp");
            return;
        }

        reviewsFacade.remove(review);
        response.sendRedirect("bookDetail?id=" + review.getBookId().getBookId());
    }
}

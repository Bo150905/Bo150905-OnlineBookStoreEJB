package controller.admin;

import bean.OrdersFacade;
import bean.BooksFacade;
import entities.Orders;
import entities.OrderItems;
import entities.Books;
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
import java.util.stream.Collectors;

@WebServlet("/admin/orders")
public class AdminOrdersServlet extends HttpServlet {

    @EJB
    private OrdersFacade ordersFacade;

    @EJB
    private BooksFacade booksFacade;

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

        if ("delete".equals(action)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Orders o = ordersFacade.find(id);
                if (o != null) {
                    ordersFacade.remove(o);
                }
            } catch (NumberFormatException e) {
            }
            response.sendRedirect(request.getContextPath() + "/admin/orders");
            return;
        }

        List<Orders> list = ordersFacade.findAllFresh();

        String keyword = request.getParameter("keyword");
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            list = list.stream()
                    .filter(o -> String.valueOf(o.getOrderId()).contains(kw)
                            || (o.getUserId() != null && o.getUserId().getEmail().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());
        }

        int totalRecords = list.size();
        int totalPages = (int) Math.ceil((double) totalRecords / RECORDS_PER_PAGE);

        int currentPage = 1;
        try {
            currentPage = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException e) {
            currentPage = 1;
        }
        if (currentPage < 1) currentPage = 1;
        if (currentPage > totalPages && totalPages > 0) currentPage = totalPages;

        int start = (currentPage - 1) * RECORDS_PER_PAGE;
        int end = Math.min(start + RECORDS_PER_PAGE, totalRecords);

        List<Orders> pagedList = list.subList(start, end);

        for (Orders o : pagedList) {
            System.out.println("Order #" + o.getOrderId() + " có " + o.getOrderItemsCollection().size() + " sản phẩm.");
        }

        request.setAttribute("orders", pagedList);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("keyword", keyword);

        RequestDispatcher rd = request.getRequestDispatcher("/admin/admin-orders.jsp");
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

        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            String paymentStatus = request.getParameter("payment_status");
            String address = request.getParameter("shippingAddress");
            String phone = request.getParameter("phone");

            Orders o = ordersFacade.find(id);
            if (o != null) {
                if (status != null && !status.isEmpty()) {
                    o.setStatus(status.trim());

                    if (status.equalsIgnoreCase("Confirmed") || status.equalsIgnoreCase("Delivered")) {
                        for (OrderItems item : o.getOrderItemsCollection()) {
                            Books book = item.getBookId();
                            int newStock = Math.max(0, book.getStock() - item.getQuantity());
                            book.setStock(newStock);
                            booksFacade.edit(book);
                        }
                    }
                }

                if (paymentStatus != null && !paymentStatus.isEmpty()) {
                    o.setPaymentStatus(paymentStatus.trim());
                }
                if (address != null && !address.isEmpty()) {
                    o.setShippingAddress(address.trim());
                }
                if (phone != null && !phone.isEmpty()) {
                    o.setPhone(phone.trim());
                }

                ordersFacade.edit(o);
            }

        } catch (NumberFormatException e) {
        }

        response.sendRedirect(request.getContextPath() + "/admin/orders");
    }
}

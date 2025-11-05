package controller;

import bean.CartFacade;
import bean.OrdersFacade;
import bean.OrderItemsFacade;
import entities.Cart;
import entities.Orders;
import entities.OrderItems;
import entities.Users;
import jakarta.ejb.EJB;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @EJB
    private CartFacade cartFacade;

    @EJB
    private OrdersFacade ordersFacade;

    @EJB
    private OrderItemsFacade orderItemsFacade;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Users user = (Users) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        List<Cart> cartItems = cartFacade.findByUser(user);
        request.setAttribute("cartItems", cartItems);

        String shippingParam = request.getParameter("shipping");
        BigDecimal shipping = BigDecimal.ZERO;
        if (shippingParam != null && shippingParam.matches("\\d+(\\.\\d+)?")) {
            shipping = new BigDecimal(shippingParam);
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Cart c : cartItems) {
            BigDecimal price = c.getBookId().getPrice();
            BigDecimal qty = BigDecimal.valueOf(c.getQuantity());
            subtotal = subtotal.add(price.multiply(qty));
        }

        BigDecimal total = subtotal.add(shipping);

        request.setAttribute("subtotal", subtotal);
        request.setAttribute("shipping", shipping);
        request.setAttribute("total", total);

        request.setAttribute("savedAddress", user.getAddress());
        request.setAttribute("savedPhone", user.getPhone());

        RequestDispatcher rd = request.getRequestDispatcher("checkout.jsp");
        rd.forward(request, response);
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

        String address = request.getParameter("address");
        String phone = request.getParameter("phone");
        String note = request.getParameter("note");
        String paymentMethod = request.getParameter("paymentMethod");

        List<Cart> cartItems = cartFacade.findByUser(user);

        if (cartItems == null || cartItems.isEmpty()) {
            request.setAttribute("error", "Your cart is empty!");
            reloadCheckout(request, response, cartItems, user);
            return;
        }

        if (address == null || address.trim().length() < 5) {
            request.setAttribute("error", "Address must be at least 5 characters long!");
            reloadCheckout(request, response, cartItems, user);
            return;
        }

        if (phone == null || !phone.matches("\\d{9,11}")) {
            request.setAttribute("error", "Phone number must contain 9–11 digits!");
            reloadCheckout(request, response, cartItems, user);
            return;
        }

        if (paymentMethod == null || paymentMethod.isEmpty()) {
            request.setAttribute("error", "Please select a payment method!");
            reloadCheckout(request, response, cartItems, user);
            return;
        }

        try {
            BigDecimal subtotal = BigDecimal.ZERO;
            for (Cart c : cartItems) {
                BigDecimal price = c.getBookId().getPrice();
                BigDecimal qty = BigDecimal.valueOf(c.getQuantity());
                subtotal = subtotal.add(price.multiply(qty));
            }

            String shippingParam = request.getParameter("shipping");
            BigDecimal shipping = BigDecimal.ZERO;
            if (shippingParam != null && shippingParam.matches("\\d+(\\.\\d+)?")) {
                shipping = new BigDecimal(shippingParam);
            }

            BigDecimal total = subtotal.add(shipping);

            Orders order = new Orders();
            order.setUserId(user);
            order.setOrderDate(new Date());
            order.setTotalAmount(total);
            order.setStatus("Pending");
            order.setShippingAddress(address);
            order.setPhone(phone);
            order.setNote(note);
            order.setPaymentMethod(paymentMethod);
            order.setPaymentStatus("Unpaid");

            ordersFacade.create(order);

            for (Cart c : cartItems) {
                OrderItems item = new OrderItems();
                item.setOrderId(order);
                item.setBookId(c.getBookId());
                item.setQuantity(c.getQuantity());
                item.setPrice(c.getBookId().getPrice());

                BigDecimal itemTotal = c.getBookId().getPrice()
                        .multiply(BigDecimal.valueOf(c.getQuantity()));
                item.setTotal(itemTotal);

                orderItemsFacade.create(item);
            }

            for (Cart c : cartItems) {
                cartFacade.remove(c);
            }

            session.setAttribute("recentOrder", order);
            response.sendRedirect("order-success.jsp");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while placing the order. Please try again!");
            reloadCheckout(request, response, cartItems, user);
        }
    }

    private void reloadCheckout(HttpServletRequest request, HttpServletResponse response,
            List<Cart> cartItems, Users user)
            throws ServletException, IOException {
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("savedAddress", user.getAddress());
        request.setAttribute("savedPhone", user.getPhone());
        RequestDispatcher rd = request.getRequestDispatcher("checkout.jsp");
        rd.forward(request, response);
    }
}

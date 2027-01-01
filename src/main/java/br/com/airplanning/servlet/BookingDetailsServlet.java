package br.com.airplanning.servlet;

import br.com.airplanning.repository.booking.BookingRepository;
import br.com.airplanning.repository.customer.CustomerRepository;
import br.com.airplanning.repository.customer.dto.BookingDTO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/booking-details")
public class BookingDetailsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UUID customerId = (UUID) req.getSession().getAttribute("customerId");
        BookingDTO booking = null;
        try {
            booking = new BookingRepository().get(UUID.fromString(String.valueOf(req.getParameter("bookingId"))), customerId);
        } catch (IllegalArgumentException e) {
            // id inválido: cai no redirecionamento abaixo
        }
        if (booking == null) {
            resp.sendRedirect("/booking");
            return;
        }

        req.setAttribute("customer", new CustomerRepository().findCustomerById(customerId));
        req.setAttribute("booking", booking);
        req.getRequestDispatcher("/booking-details.jsp").forward(req, resp);
    }
}

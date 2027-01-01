package br.com.airplanning.servlet;

import br.com.airplanning.model.Booking;
import br.com.airplanning.model.Flight;
import br.com.airplanning.repository.booking.BookingRepository;
import br.com.airplanning.repository.customer.CustomerRepository;
import br.com.airplanning.repository.flight.FlightRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        UUID customerId = (UUID) session.getAttribute("customerId");


        if (customerId == null) {
            resp.sendRedirect("/login");
            return;
        }


        Flight flight = findFlight(req.getParameter("flightId"));
        if (flight == null) {
            resp.sendRedirect("/home");
            return;
        }
        showCheckout(req, resp, customerId, flight);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        UUID customerId = (UUID) session.getAttribute("customerId");
        Flight flight = findFlight(req.getParameter("flightId"));
        UUID seatId = parseId(req.getParameter("seatId"));
        if (flight == null || seatId == null) {
            resp.sendRedirect("/home");
            return;
        }

        Booking booking = new Booking(UUID.randomUUID(), LocalDateTime.now(), customerId, flight.getId(), seatId);
        if (new BookingRepository().save(booking)) {
            resp.sendRedirect("/booking");
            return;
        }
        req.setAttribute("errorMessage", "Esse assento acabou de ser reservado. Escolha outro.");
        showCheckout(req, resp, customerId, flight);
    }

    private void showCheckout(HttpServletRequest req, HttpServletResponse resp, UUID customerId, Flight flight)
            throws ServletException, IOException {
        req.setAttribute("customer", new CustomerRepository().findCustomerById(customerId));
        req.setAttribute("flight", flight);
        req.setAttribute("seats", new FlightRepository().getAvailableSeats(flight.getId()));
        req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
    }

    private Flight findFlight(String idParam) {
        UUID id = parseId(idParam);
        return id == null ? null : new FlightRepository().getFlightById(id);
    }

    private UUID parseId(String value) {
        try {
            return value == null ? null : UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}


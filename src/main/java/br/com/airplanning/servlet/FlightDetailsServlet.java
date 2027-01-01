package br.com.airplanning.servlet;

import br.com.airplanning.model.Flight;
import br.com.airplanning.repository.flight.FlightRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/detalhes-voos")
public class FlightDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        FlightRepository flightRepository = new FlightRepository();
        Flight flight;
        try {
            flight = flightRepository.getFlightById(UUID.fromString(String.valueOf(req.getParameter("flightId"))));
        } catch (IllegalArgumentException e) {
            flight = null;
        }
        if (flight == null) {
            resp.sendRedirect("/admin/visualizar-voos");
            return;
        }

        req.setAttribute("flight", flight);
        req.setAttribute("availableSeats", flightRepository.getAvailableSeats(flight.getId()).size());
        req.getRequestDispatcher("/admin/detalhes-voos.jsp").forward(req, resp);
    }
}

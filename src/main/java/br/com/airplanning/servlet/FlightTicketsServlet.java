package br.com.airplanning.servlet;

import br.com.airplanning.repository.flight.FlightRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/passagens")
public class FlightTicketsServlet extends HttpServlet {


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("flights", new FlightRepository().search(
                req.getParameter("origem"),
                req.getParameter("destino"),
                parseDate(req.getParameter("partida")),
                parseDate(req.getParameter("retorno"))));
        req.getRequestDispatcher("/passagens.jsp").forward(req, resp);
    }

    private LocalDate parseDate(String value) {
        try {
            return value == null || value.isEmpty() ? null : LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

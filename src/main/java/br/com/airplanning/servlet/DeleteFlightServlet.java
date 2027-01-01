package br.com.airplanning.servlet;

import br.com.airplanning.repository.flight.FlightRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/admin/excluir-voo")
public class DeleteFlightServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean deleted;
        try {
            deleted = new FlightRepository().deleteFlight(UUID.fromString(String.valueOf(req.getParameter("flightId"))));
        } catch (IllegalArgumentException e) {
            deleted = false;
        }
        resp.sendRedirect("/admin/visualizar-voos?excluido=" + (deleted ? "sim" : "nao"));
    }
}

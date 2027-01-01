package br.com.airplanning.servlet;

import br.com.airplanning.repository.contact.ContactRepository;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/contact")
public class ContactServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/contato.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nome = limit(req.getParameter("nome"), 200);
        String telefone = limit(req.getParameter("telefone"), 50);
        String comentario = limit(req.getParameter("comentario"), 2000);

        if (nome.isEmpty() || telefone.isEmpty() || comentario.isEmpty()) {
            req.setAttribute("errorMessage", "Preencha todos os campos.");
        } else {
            UUID customerId = (UUID) req.getSession().getAttribute("customerId");
            new ContactRepository().save(nome, telefone, comentario, customerId);
            req.setAttribute("successMessage", "Mensagem enviada! Obrigado pelo contato.");
        }
        req.getRequestDispatcher("/contato.jsp").forward(req, resp);
    }

    private String limit(String value, int max) {
        String text = value == null ? "" : value.trim();
        return text.length() > max ? text.substring(0, max) : text;
    }
}

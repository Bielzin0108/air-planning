package br.com.airplanning.servlet;

import br.com.airplanning.enums.TypeCustomer;
import br.com.airplanning.model.Customer;
import br.com.airplanning.repository.customer.CustomerRepository;
import br.com.airplanning.security.Criptografia;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet({"/signup", "/cadastro"})
public class SignUpServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/signup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String nome = trim(req.getParameter("nome"));
        String numero = trim(req.getParameter("numero"));
        String email = trim(req.getParameter("email"));
        String senha = req.getParameter("senha");
        String cpf = trim(req.getParameter("cpf"));

        if (nome.isEmpty() || numero.isEmpty() || cpf.isEmpty() || !email.contains("@")
                || senha == null || senha.length() < 6) {
            fail(req, resp, "Preencha todos os campos. A senha precisa de pelo menos 6 caracteres.");
            return;
        }

        Customer customer = new Customer(nome, numero, email, Criptografia.gerarHash(senha), cpf, TypeCustomer.CLIENTE);
        if (!new CustomerRepository().createCustomer(customer)) {
            fail(req, resp, "Já existe uma conta com esse e-mail.");
            return;
        }

        req.getSession().setAttribute("successMessage", "Cadastro realizado! Faça login para continuar.");
        resp.sendRedirect("/login");
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String message) throws ServletException, IOException {
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher("/signup.jsp").forward(req, resp);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}

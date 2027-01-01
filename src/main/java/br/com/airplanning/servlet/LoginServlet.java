package br.com.airplanning.servlet;

import br.com.airplanning.enums.TypeCustomer;
import br.com.airplanning.filter.SessionFilter;
import br.com.airplanning.model.Customer;
import br.com.airplanning.repository.customer.CustomerRepository;
import br.com.airplanning.security.AuthCookie;
import br.com.airplanning.security.Criptografia;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("successMessage", session.getAttribute("successMessage"));
        session.removeAttribute("successMessage");
        req.getRequestDispatcher("login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");

        CustomerRepository customerRepository = new CustomerRepository();
        Customer customer = customerRepository.findCustomerByEmail(email);

        if (customer == null || !Criptografia.conferir(senha, customer.getPassword())) {
            req.setAttribute("errorMessage", "Email ou senha incorretos!");
            req.getRequestDispatcher("login.jsp").forward(req, resp);
            return;
        }

        SessionFilter.login(req.getSession(), customer);
        AuthCookie.gravar(req, resp, customer.getId());

        // Redirecionar com base no tipo do usuário
        boolean admin = customer.getType() == TypeCustomer.ADMIN;
        resp.sendRedirect(admin ? "/admin/dashboard" : "/home");
    }
}
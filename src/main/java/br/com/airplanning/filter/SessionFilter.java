package br.com.airplanning.filter;

import br.com.airplanning.model.Customer;
import br.com.airplanning.repository.customer.CustomerRepository;
import br.com.airplanning.security.AuthCookie;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

/**
 * Runs before the other filters (declared in web.xml): sets the request encoding and
 * restores the logged-in user from the signed cookie when the session is new.
 */
public class SessionFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        req.setCharacterEncoding("UTF-8");

        if (isStatic(req.getRequestURI())) {
            // Images and styles are the same for everyone: the CDN keeps them until the next deploy
            ((HttpServletResponse) response).setHeader("Cache-Control", "public, max-age=3600, s-maxage=604800");
        } else if (!isLogged(req)) {
            UUID customerId = AuthCookie.ler(req);
            Customer customer = customerId == null ? null : new CustomerRepository().findCustomerById(customerId);
            if (customer != null) {
                login(req.getSession(), customer);
            }
        }
        chain.doFilter(request, response);
    }

    public static void login(HttpSession session, Customer customer) {
        session.setAttribute("user", customer);
        session.setAttribute("customerId", customer.getId());
        session.setAttribute("userType", customer.getType().toString());
    }

    private boolean isLogged(HttpServletRequest req) {
        return req.getSession(false) != null && req.getSession(false).getAttribute("user") != null;
    }

    private boolean isStatic(String uri) {
        return uri.matches(".*\\.(css|png|jpg|webp|svg|ttf|ico)$");
    }

    @Override
    public void destroy() {
    }
}

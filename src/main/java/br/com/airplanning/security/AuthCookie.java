package br.com.airplanning.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

/**
 * Signed login cookie. HttpSession lives in the memory of one container, so this is what
 * keeps the user logged in when the request reaches another one or after a restart.
 */
public class AuthCookie {

    private static final String NOME = "auth";
    private static final long VALIDADE_SEGUNDOS = 12 * 60 * 60;
    private static final byte[] CHAVE = carregarChave();

    private AuthCookie() {
    }

    public static void gravar(HttpServletRequest req, HttpServletResponse resp, UUID customerId) {
        long expiraEm = System.currentTimeMillis() / 1000 + VALIDADE_SEGUNDOS;
        String conteudo = customerId + "." + expiraEm;
        enviar(req, resp, conteudo + "." + assinar(conteudo), VALIDADE_SEGUNDOS);
    }

    public static void apagar(HttpServletRequest req, HttpServletResponse resp) {
        enviar(req, resp, "", 0);
    }

    // Retorna o id do cliente logado, ou null se o cookie não existe, expirou ou foi alterado
    public static UUID ler(HttpServletRequest req) {
        if (req.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : req.getCookies()) {
            if (NOME.equals(cookie.getName())) {
                return validar(cookie.getValue());
            }
        }
        return null;
    }

    private static UUID validar(String valor) {
        try {
            String[] partes = valor.split("\\.");
            String conteudo = partes[0] + "." + partes[1];
            boolean assinaturaOk = MessageDigest.isEqual(
                    assinar(conteudo).getBytes(StandardCharsets.US_ASCII),
                    partes[2].getBytes(StandardCharsets.US_ASCII));
            boolean valido = assinaturaOk && Long.parseLong(partes[1]) > System.currentTimeMillis() / 1000;
            return valido ? UUID.fromString(partes[0]) : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static void enviar(HttpServletRequest req, HttpServletResponse resp, String valor, long maxAge) {
        boolean https = req.isSecure() || "https".equals(req.getHeader("X-Forwarded-Proto"));
        resp.addHeader("Set-Cookie", NOME + "=" + valor + "; Path=/; Max-Age=" + maxAge
                + "; HttpOnly; SameSite=Lax" + (https ? "; Secure" : ""));
    }

    private static String assinar(String conteudo) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CHAVE, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(conteudo.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] carregarChave() {
        String segredo = System.getenv("SESSION_SECRET");
        if (segredo != null && !segredo.trim().isEmpty()) {
            return segredo.trim().getBytes(StandardCharsets.UTF_8);
        }
        byte[] aleatoria = new byte[32];
        new SecureRandom().nextBytes(aleatoria);
        return aleatoria;
    }
}

package br.com.airplanning.config;

import br.com.airplanning.security.Criptografia;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@WebListener
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        for (int attempt = 1; ; attempt++) {
            try {
                initialize();
                return;
            } catch (SQLException | IOException e) {
                if (attempt == 3) {
                    throw new IllegalStateException("Could not initialize the database", e);
                }
            }
        }
    }

    private void initialize() throws SQLException, IOException {
        try (Connection connection = ConnectionPoolConfig.getConnection();
             Statement stmt = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                if (ConnectionPoolConfig.isH2()) {
                    stmt.execute("CREATE ALIAS IF NOT EXISTS GEN_RANDOM_UUID FOR \"java.util.UUID.randomUUID\"");
                } else {
                    // Several containers can start together: only one runs the scripts at a time
                    stmt.execute("SELECT pg_advisory_xact_lock(4190626)");
                }
                stmt.execute(readScriptFromFile("/script.sql"));
                stmt.execute(readScriptFromFile("/InsertData.sql"));
                createAdmin(connection);
                connection.commit();
            } catch (SQLException | IOException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // ADMIN_PASSWORD defines the admin login. Without it, "admin" is used only on the local H2 database.
    private void createAdmin(Connection connection) throws SQLException {
        String password = System.getenv("ADMIN_PASSWORD");
        if (password == null || password.trim().isEmpty()) {
            if (!ConnectionPoolConfig.isH2()) {
                return;
            }
            password = "admin";
        }
        String email = "admin@gmail.com";
        try (PreparedStatement select = connection.prepareStatement("SELECT PASSWORD FROM CUSTOMER WHERE EMAIL = ?")) {
            select.setString(1, email);
            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    if (!Criptografia.conferir(password, rs.getString("PASSWORD"))) {
                        updateAdmin(connection, email, password);
                    }
                    return;
                }
            }
        }
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO CUSTOMER (NAME, PHONE, DOCUMENT, TYPE, EMAIL, PASSWORD) "
                        + "VALUES ('admin', '11000000000', '00000000000', 'ADMIN', ?, ?)")) {
            insert.setString(1, email);
            insert.setString(2, Criptografia.gerarHash(password));
            insert.executeUpdate();
        }
    }

    private void updateAdmin(Connection connection, String email, String password) throws SQLException {
        try (PreparedStatement update = connection.prepareStatement(
                "UPDATE CUSTOMER SET PASSWORD = ? WHERE EMAIL = ? AND TYPE = 'ADMIN'")) {
            update.setString(1, Criptografia.gerarHash(password));
            update.setString(2, email);
            update.executeUpdate();
        }
    }

    private String readScriptFromFile(String path) throws IOException {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                throw new IOException("Script file not found: " + path);
            }
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent servletContextEvent) {
    }
}

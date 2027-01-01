package br.com.airplanning.config;

import org.apache.commons.dbcp2.BasicDataSource;

import java.net.URI;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Uses PostgreSQL when DATABASE_URL is set (production) and a local H2 file otherwise.
 */
public class ConnectionPoolConfig {

    private static final BasicDataSource DATA_SOURCE = createDataSource();

    private ConnectionPoolConfig() {
    }

    private static BasicDataSource createDataSource() {
        BasicDataSource dataSource = new BasicDataSource();
        String databaseUrl = System.getenv("DATABASE_URL");

        if (databaseUrl == null || databaseUrl.trim().isEmpty()) {
            dataSource.setDriverClassName("org.h2.Driver");
            dataSource.setUrl("jdbc:h2:~/air-planning;AUTO_SERVER=TRUE;MODE=PostgreSQL");
            dataSource.setUsername("sa");
            dataSource.setPassword("sa");
        } else {
            URI uri = URI.create(databaseUrl.trim());
            String[] credentials = uri.getRawUserInfo().split(":", 2);
            int port = uri.getPort() == -1 ? 5432 : uri.getPort();

            dataSource.setDriverClassName("org.postgresql.Driver");
            // prepareThreshold=0 keeps the driver compatible with transaction poolers such as PgBouncer
            dataSource.setUrl("jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getPath()
                    + "?sslmode=require&prepareThreshold=0");
            dataSource.setUsername(decode(credentials[0]));
            dataSource.setPassword(decode(credentials[1]));
            dataSource.setTestOnBorrow(true);
        }

        dataSource.setMinIdle(0);
        dataSource.setMaxIdle(5);
        dataSource.setMaxTotal(10);
        dataSource.setMaxWaitMillis(10_000);
        return dataSource;
    }

    private static String decode(String value) {
        // URLDecoder would turn "+" into a space, which is valid inside a password
        return URI.create("x:?" + value).getSchemeSpecificPart().substring(1);
    }

    public static boolean isH2() {
        return DATA_SOURCE.getUrl().startsWith("jdbc:h2:");
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }
}

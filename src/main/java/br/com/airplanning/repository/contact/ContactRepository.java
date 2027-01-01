package br.com.airplanning.repository.contact;

import br.com.airplanning.config.ConnectionPoolConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

public class ContactRepository {

    public void save(String name, String phone, String message, UUID customerId) {
        String SQL = "INSERT INTO CONTACT_MESSAGE (NAME, PHONE, MESSAGE, CUSTOMER_ID) VALUES (?, ?, ?, ?)";

        try (Connection con = ConnectionPoolConfig.getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(SQL)) {
            preparedStatement.setString(1, name);
            preparedStatement.setString(2, phone);
            preparedStatement.setString(3, message);
            preparedStatement.setObject(4, customerId);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível salvar a mensagem", e);
        }
    }
}

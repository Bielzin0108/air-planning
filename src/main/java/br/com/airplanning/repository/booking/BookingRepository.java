package br.com.airplanning.repository.booking;

import br.com.airplanning.config.ConnectionPoolConfig;
import br.com.airplanning.model.Booking;
import br.com.airplanning.repository.customer.dto.BookingDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingRepository {

    // Ocupa o assento e cria a reserva na mesma transação. Retorna false se o assento já foi reservado.
    public boolean save(Booking booking) {
        String takeSeat = "UPDATE SEATS SET AVAILABLE = FALSE WHERE ID = ? AND FLIGHT_ID = ? AND AVAILABLE = TRUE";
        String insert = "INSERT INTO BOOKING (ID, RESERVATION_DATE, CUSTOMER_ID, FLIGHT_ID, SEAT_ID) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = ConnectionPoolConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement seat = connection.prepareStatement(takeSeat);
                 PreparedStatement preparedStatement = connection.prepareStatement(insert)) {
                seat.setObject(1, booking.getSeatId());
                seat.setObject(2, booking.getFlightId());
                if (seat.executeUpdate() == 0) {
                    connection.rollback();
                    return false;
                }

                preparedStatement.setObject(1, booking.getId());
                preparedStatement.setTimestamp(2, Timestamp.valueOf(booking.getReservationDate()));
                preparedStatement.setObject(3, booking.getCustomerId());
                preparedStatement.setObject(4, booking.getFlightId());
                preparedStatement.setObject(5, booking.getSeatId());
                preparedStatement.executeUpdate();
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível criar a reserva", e);
        }
    }

    // Só retorna a reserva se ela pertencer ao cliente informado
    public BookingDTO get(UUID bookingId, UUID customerId) {
        String SQL = "SELECT BOOKING.RESERVATION_DATE AS DATA_RESERVA, " +
                "FLIGHT.FLIGHT_NUMBER AS NUMERO_VOO, " +
                "FLIGHT.DEPARTURE_DATE_TIME AS HORA_SAIDA, " +
                "FLIGHT.ARRIVAL_DATE_TIME AS HORA_CHEGADA, " +
                "FLIGHT.ORIGIN AS ORIGEM, " +
                "FLIGHT.PRICE AS PRECO, " +
                "DESTINATION.COUNTRY AS PAIS, " +
                "DESTINATION.CITY AS CIDADE, " +
                "SEATS.SEAT_NUMBER AS NUMERO_ASSENTO, " +
                "SEATS.AVAILABLE AS DISPONIVEL " +
                "FROM BOOKING " +
                "JOIN FLIGHT ON BOOKING.FLIGHT_ID = FLIGHT.ID " +
                "JOIN DESTINATION ON DESTINATION.ID = FLIGHT.DESTINATION_ID " +
                "JOIN SEATS ON BOOKING.SEAT_ID = SEATS.ID " +
                "WHERE BOOKING.ID = ? AND BOOKING.CUSTOMER_ID = ?";

        BookingDTO booking = null;

        try (Connection connection = ConnectionPoolConfig.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL)) {
            preparedStatement.setObject(1, bookingId);
            preparedStatement.setObject(2, customerId);
            ResultSet rs = preparedStatement.executeQuery();

            if (rs.next()) {
                booking = new BookingDTO(
                        rs.getTimestamp("DATA_RESERVA").toLocalDateTime(),
                        rs.getString("NUMERO_VOO"),
                        rs.getTimestamp("HORA_SAIDA").toLocalDateTime(),
                        rs.getTimestamp("HORA_CHEGADA").toLocalDateTime(),
                        rs.getString("ORIGEM"),
                        rs.getDouble("PRECO"),
                        rs.getString("PAIS"),
                        rs.getString("CIDADE"),
                        rs.getInt("NUMERO_ASSENTO"),
                        rs.getBoolean("DISPONIVEL")
                );
            }
            return booking;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public List<Booking> getAllByUserId(final UUID customerId) {
        String SQL = "SELECT * FROM BOOKING WHERE CUSTOMER_ID = ?";
        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = ConnectionPoolConfig.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL)) {

            preparedStatement.setObject(1, customerId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    Booking booking = new Booking(
                            resultSet.getObject("ID", UUID.class),
                            resultSet.getTimestamp("RESERVATION_DATE").toLocalDateTime(),
                            resultSet.getObject("CUSTOMER_ID", UUID.class),
                            resultSet.getObject("FLIGHT_ID", UUID.class),
                            resultSet.getObject("SEAT_ID", UUID.class)
                    );
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching bookings for customer ID: " + customerId, e);
        }

        return bookings;
    }

}
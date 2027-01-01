package br.com.airplanning.repository.flight;

import br.com.airplanning.config.ConnectionPoolConfig;
import br.com.airplanning.model.Flight;
import br.com.airplanning.model.Seats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FlightRepository {

    private static final int ASSENTOS_POR_VOO = 30;
    private static final String IMAGEM_PADRAO = "/img/vacation.png";
    private static final String SELECT = "SELECT FLIGHT.*, DESTINATION.CITY, DESTINATION.COUNTRY FROM FLIGHT "
            + "LEFT JOIN DESTINATION ON DESTINATION.ID = FLIGHT.DESTINATION_ID ";

    // Cria o voo e os assentos na mesma transação, para não existir voo sem assento
    public void createFlight(Flight flight) {
        String insertFlight = "INSERT INTO FLIGHT (ID, FLIGHT_NUMBER, DEPARTURE_DATE_TIME, ARRIVAL_DATE_TIME, ORIGIN, PRICE, DESTINATION_ID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String insertSeat = "INSERT INTO SEATS (SEAT_NUMBER, AVAILABLE, FLIGHT_ID) VALUES (?, TRUE, ?)";
        UUID id = UUID.randomUUID();

        try (Connection con = ConnectionPoolConfig.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement flightStatement = con.prepareStatement(insertFlight);
                 PreparedStatement seatStatement = con.prepareStatement(insertSeat)) {
                flightStatement.setObject(1, id);
                flightStatement.setString(2, flight.getFlightNumber());
                flightStatement.setTimestamp(3, Timestamp.valueOf(flight.getDepartureDateTime()));
                flightStatement.setTimestamp(4, Timestamp.valueOf(flight.getArrivalDateTime()));
                flightStatement.setString(5, flight.getOrigin());
                flightStatement.setDouble(6, flight.getPrice());
                flightStatement.setObject(7, flight.getDestinationId());
                flightStatement.executeUpdate();

                for (int numero = 1; numero <= ASSENTOS_POR_VOO; numero++) {
                    seatStatement.setInt(1, numero);
                    seatStatement.setObject(2, id);
                    seatStatement.addBatch();
                }
                seatStatement.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível criar o voo", e);
        }
    }

    public Flight getFlightById(UUID flightId) {
        List<Flight> flights = query(SELECT + "WHERE FLIGHT.ID = ?", flightId);
        return flights.isEmpty() ? null : flights.get(0);
    }

    public List<Flight> getAllFlights() {
        return query(SELECT + "ORDER BY FLIGHT.DEPARTURE_DATE_TIME");
    }

    public List<Flight> getUpcomingFlights() {
        return query(SELECT + "WHERE FLIGHT.DEPARTURE_DATE_TIME > CURRENT_TIMESTAMP ORDER BY FLIGHT.DEPARTURE_DATE_TIME");
    }

    // Voos que partem a partir de "departure" e chegam até "arrival". Filtros vazios são ignorados.
    public List<Flight> search(String origin, String destination, LocalDate departure, LocalDate arrival) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE FLIGHT.DEPARTURE_DATE_TIME > CURRENT_TIMESTAMP ");
        List<Object> params = new ArrayList<>();

        if (origin != null && !origin.trim().isEmpty()) {
            sql.append("AND LOWER(FLIGHT.ORIGIN) LIKE ? ");
            params.add("%" + origin.trim().toLowerCase() + "%");
        }
        if (destination != null && !destination.trim().isEmpty()) {
            sql.append("AND (LOWER(DESTINATION.CITY) LIKE ? OR LOWER(DESTINATION.COUNTRY) LIKE ?) ");
            params.add("%" + destination.trim().toLowerCase() + "%");
            params.add("%" + destination.trim().toLowerCase() + "%");
        }
        if (departure != null) {
            sql.append("AND FLIGHT.DEPARTURE_DATE_TIME >= ? ");
            params.add(Timestamp.valueOf(departure.atStartOfDay()));
        }
        if (arrival != null) {
            sql.append("AND FLIGHT.ARRIVAL_DATE_TIME < ? ");
            params.add(Timestamp.valueOf(arrival.plusDays(1).atStartOfDay()));
        }
        return query(sql.append("ORDER BY FLIGHT.PRICE").toString(), params.toArray());
    }

    // Retorna false quando o voo não existe ou já tem reservas
    public boolean deleteFlight(UUID flightId) {
        String deleteSeats = "DELETE FROM SEATS WHERE FLIGHT_ID = ? AND NOT EXISTS (SELECT 1 FROM BOOKING WHERE BOOKING.FLIGHT_ID = SEATS.FLIGHT_ID)";
        String deleteFlight = "DELETE FROM FLIGHT WHERE ID = ? AND NOT EXISTS (SELECT 1 FROM BOOKING WHERE BOOKING.FLIGHT_ID = FLIGHT.ID)";

        try (Connection con = ConnectionPoolConfig.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement seats = con.prepareStatement(deleteSeats);
                 PreparedStatement flight = con.prepareStatement(deleteFlight)) {
                seats.setObject(1, flightId);
                seats.executeUpdate();
                flight.setObject(1, flightId);
                boolean deleted = flight.executeUpdate() > 0;
                con.commit();
                return deleted;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível remover o voo", e);
        }
    }

    public List<Seats> getAvailableSeats(UUID flightId) {
        String SQL = "SELECT * FROM SEATS WHERE FLIGHT_ID = ? AND AVAILABLE = TRUE ORDER BY SEAT_NUMBER";
        List<Seats> seats = new ArrayList<>();

        try (Connection connection = ConnectionPoolConfig.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SQL)) {
            preparedStatement.setObject(1, flightId);
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    seats.add(new Seats(
                            rs.getObject("ID", UUID.class),
                            rs.getInt("SEAT_NUMBER"),
                            rs.getBoolean("AVAILABLE"),
                            rs.getObject("FLIGHT_ID", UUID.class)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível buscar os assentos", e);
        }
        return seats;
    }

    private List<Flight> query(String sql, Object... params) {
        List<Flight> flights = new ArrayList<>();

        try (Connection con = ConnectionPoolConfig.getConnection();
             PreparedStatement preparedStatement = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                preparedStatement.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = preparedStatement.executeQuery()) {
                while (rs.next()) {
                    String imageUrl = rs.getString("IMAGE_URL");
                    Flight flight = new Flight(
                            rs.getObject("ID", UUID.class),
                            rs.getString("FLIGHT_NUMBER"),
                            rs.getTimestamp("DEPARTURE_DATE_TIME").toLocalDateTime(),
                            rs.getTimestamp("ARRIVAL_DATE_TIME").toLocalDateTime(),
                            rs.getString("ORIGIN"),
                            rs.getDouble("PRICE"),
                            rs.getObject("DESTINATION_ID", UUID.class),
                            imageUrl == null ? IMAGEM_PADRAO : imageUrl);
                    flight.setDestination(rs.getString("CITY"), rs.getString("COUNTRY"));
                    flights.add(flight);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Não foi possível buscar os voos", e);
        }
        return flights;
    }
}

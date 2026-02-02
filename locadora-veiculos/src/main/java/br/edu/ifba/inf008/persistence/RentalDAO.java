package br.edu.ifba.inf008.persistence;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class RentalDAO {

    public void saveRental(int vehicleId, int customerId, LocalDate start, LocalDate end,
                           String location, double baseRate, double insuranceFee, double totalAmount) throws SQLException {

        String sql = "INSERT INTO rentals " +
                "(vehicle_id, customer_id, rental_type, start_date, scheduled_end_date, " +
                "pickup_location, initial_mileage, base_rate, insurance_fee, total_amount) " +
                "VALUES (?, ?, 'DAILY', ?, ?, ?, 0, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, vehicleId);
            stmt.setInt(2, customerId);
            stmt.setDate(3, Date.valueOf(start));
            stmt.setDate(4, Date.valueOf(end));
            stmt.setString(5, location);
            stmt.setDouble(6, baseRate);
            stmt.setDouble(7, insuranceFee);
            stmt.setDouble(8, totalAmount);

            stmt.executeUpdate();
        }
    }

    public void finalizeRental(int rentalId) throws SQLException {
        String sqlRental = "UPDATE rentals SET actual_end_date = NOW(), rental_status = 'COMPLETED' WHERE rental_id = ?";
        String sqlVehicle = "UPDATE vehicles SET status = 'AVAILABLE' WHERE vehicle_id = (SELECT vehicle_id FROM rentals WHERE rental_id = ?)";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement stmt1 = conn.prepareStatement(sqlRental);
                 PreparedStatement stmt2 = conn.prepareStatement(sqlVehicle)) {

                stmt1.setInt(1, rentalId);
                stmt1.executeUpdate();

                stmt2.setInt(1, rentalId);
                stmt2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
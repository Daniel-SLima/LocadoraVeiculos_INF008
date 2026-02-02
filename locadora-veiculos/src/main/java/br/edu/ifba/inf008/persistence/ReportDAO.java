package br.edu.ifba.inf008.persistence;

import br.edu.ifba.inf008.model.RentalReportItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public Map<String, Integer> getVehiclesByFuelType() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT fuel_type, COUNT(*) as total FROM vehicles GROUP BY fuel_type";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("fuel_type"), rs.getInt("total"));
            }
        }
        return stats;
    }

    public List<RentalReportItem> getRentalHistory() throws SQLException {
        List<RentalReportItem> history = new ArrayList<>();

        String sql = "SELECT r.rental_id, " +
                "COALESCE(c.company_name, CONCAT(c.first_name, ' ', c.last_name), c.email) as client_name, " +
                "v.make, v.model, r.start_date, r.total_amount, r.rental_status, r.pickup_location " +
                "FROM rentals r " +
                "JOIN customers c ON r.customer_id = c.customer_id " +
                "JOIN vehicles v ON r.vehicle_id = v.vehicle_id " +
                "ORDER BY r.rental_id DESC";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                history.add(new RentalReportItem(
                        rs.getInt("rental_id"),
                        rs.getString("client_name"),
                        rs.getString("make"),
                        rs.getString("model"),
                        rs.getDate("start_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("rental_status"),
                        rs.getString("pickup_location")
                ));
            }
        }
        return history;
    }
}
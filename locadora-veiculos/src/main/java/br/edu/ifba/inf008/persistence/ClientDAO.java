package br.edu.ifba.inf008.persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    public List<String> getAllClientEmails() throws SQLException {
        List<String> emails = new ArrayList<>();
        String sql = "SELECT email FROM customers";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                emails.add(rs.getString("email"));
            }
        }
        return emails;
    }

    public int getClientIdByEmail(String email) throws SQLException {
        String sql = "SELECT customer_id FROM customers WHERE email = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("customer_id");
            }
        }
        return -1;
    }
}
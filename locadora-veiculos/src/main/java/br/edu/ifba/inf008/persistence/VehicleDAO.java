package br.edu.ifba.inf008.persistence;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.sql.*;
import java.util.*;

public class VehicleDAO {

    private final Gson gson = new Gson();

    public List<String> getAllVehicleTypes() throws SQLException {
        List<String> types = new ArrayList<>();
        String sql = "SELECT type_name FROM vehicle_types";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String rawName = rs.getString("type_name");
                types.add(formatarNome(rawName));
            }
        }
        return types;
    }

    public List<Map<String, Object>> getVehiclesByType(String typeName) throws SQLException {
        List<Map<String, Object>> vehicles = new ArrayList<>();

        String sql = "SELECT v.*, vt.daily_rate, vt.additional_fees " +
                "FROM vehicles v " +
                "JOIN vehicle_types vt ON v.type_id = vt.type_id " +
                "WHERE UPPER(vt.type_name) = ? AND v.status = 'AVAILABLE'";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, typeName.toUpperCase());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", rs.getInt("vehicle_id"));
                data.put("make", rs.getString("make"));
                data.put("model", rs.getString("model"));
                data.put("year", rs.getInt("year"));
                data.put("fuelType", rs.getString("fuel_type"));
                data.put("transmission", rs.getString("transmission"));
                data.put("mileage", rs.getDouble("mileage"));
                data.put("baseRate", rs.getDouble("daily_rate"));

                String jsonFees = rs.getString("additional_fees");
                Map<String, Double> feesMap = gson.fromJson(jsonFees,
                        new TypeToken<Map<String, Double>>(){}.getType());

                data.put("fees", feesMap);
                vehicles.add(data);
            }
        }
        return vehicles;
    }

    public void rentVehicle(int vehicleId) throws SQLException {
        String sql = "UPDATE vehicles SET status = 'RENTED' WHERE vehicle_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, vehicleId);
            stmt.executeUpdate();
        }
    }

    private String formatarNome(String nomeBanco) {
        if (nomeBanco == null || nomeBanco.isEmpty()) return "";

        if (nomeBanco.equalsIgnoreCase("SUV")) {
            return "SUV";
        }

        return nomeBanco.substring(0, 1).toUpperCase() + nomeBanco.substring(1).toLowerCase();
    }
}
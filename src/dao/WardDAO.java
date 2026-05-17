package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Ward;
import util.DBConnection;

public class WardDAO {

    public void addWard(Ward ward) {
        String sql = "INSERT INTO ward (type) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ward.getType());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateWard(Ward ward) {
        String sql = "UPDATE ward SET type=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ward.getType());
            pstmt.setInt(2, ward.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteWard(int id) {
        String sql = "DELETE FROM ward WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Ward> getAllWards() {
        List<Ward> wards = new ArrayList<>();
        String sql = "SELECT * FROM ward";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                wards.add(new Ward(rs.getInt("id"), rs.getString("type")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return wards;
    }
}

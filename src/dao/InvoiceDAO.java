package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Invoice;
import util.DBConnection;

public class InvoiceDAO {
    
    public void addInvoice(Invoice inv) {
        String query = "INSERT INTO invoice (patient_id, total_amount, date_issued) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(query)) {
            pst.setInt(1, inv.getPatientId());
            pst.setDouble(2, inv.getTotalAmount());
            pst.setString(3, inv.getDateIssued());
            pst.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> list = new ArrayList<>();
        String query = "SELECT * FROM invoice";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                list.add(new Invoice(
                    rs.getInt("id"),
                    rs.getInt("patient_id"),
                    rs.getDouble("total_amount"),
                    rs.getString("date_issued")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}

package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Medication;
import model.Prescription;
import util.DBConnection;

public class MedicalRecordDAO {

    /**
     * Retrieves all prescriptions (with their medications) for a specific patient.
     */
    public List<Prescription> getPrescriptionsForPatient(int patientId) {
        List<Prescription> prescriptions = new ArrayList<>();
        String sql = "SELECT p.id as pres_id, p.doctor_id, p.details, " +
                     "m.id as med_id, m.medication_name, m.dosage " +
                     "FROM prescription p " +
                     "LEFT JOIN medication m ON p.id = m.prescription_id " +
                     "WHERE p.patient_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, patientId);
            try (ResultSet rs = pstmt.executeQuery()) {
                
                Prescription currentPrescription = null;
                
                while (rs.next()) {
                    int presId = rs.getInt("pres_id");
                    
                    // Create new Prescription object if we've moved to a new prescription ID
                    if (currentPrescription == null || currentPrescription.getId() != presId) {
                        currentPrescription = new Prescription(
                            presId,
                            patientId,
                            rs.getInt("doctor_id"),
                            rs.getString("details")
                        );
                        prescriptions.add(currentPrescription);
                    }
                    
                    // If there is an associated medication, attach it
                    int medId = rs.getInt("med_id");
                    if (!rs.wasNull()) {
                        Medication med = new Medication(
                            medId,
                            presId,
                            rs.getString("medication_name"),
                            rs.getString("dosage")
                        );
                        currentPrescription.getMedications().add(med);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prescriptions;
    }

    public synchronized int addPrescription(Prescription p) {
        String sql = "INSERT INTO prescription (patient_id, doctor_id, details) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, p.getPatientId());
            pstmt.setInt(2, p.getDoctorId());
            pstmt.setString(3, p.getDetails());
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int presId = rs.getInt(1);
                    p.setId(presId);
                    
                    // Insert all medications internally
                    String medSql = "INSERT INTO medication (prescription_id, medication_name, dosage) VALUES (?, ?, ?)";
                    try (PreparedStatement medStmt = conn.prepareStatement(medSql)) {
                        for (Medication m : p.getMedications()) {
                            medStmt.setInt(1, presId);
                            medStmt.setString(2, m.getMedicationName());
                            medStmt.setString(3, m.getDosage());
                            medStmt.addBatch();
                        }
                        medStmt.executeBatch();
                    }
                    return presId;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
}

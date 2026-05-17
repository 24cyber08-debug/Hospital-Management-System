package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import model.Patient;
import util.DBConnection;

public class PatientDAO {

    private Map<Integer, Patient> patientCache = new ConcurrentHashMap<>();

    public synchronized void addPatient(Patient patient) {
        String sql = "INSERT INTO patient (name, age, disease, visit_count, admission_duration_days, ward_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, patient.getName());
            pstmt.setInt(2, patient.getAge());
            pstmt.setString(3, patient.getDisease());
            pstmt.setInt(4, patient.getVisitCount());
            pstmt.setInt(5, patient.getAdmissionDurationDays());
            if (patient.getWardId() > 0) pstmt.setInt(6, patient.getWardId());
            else pstmt.setNull(6, java.sql.Types.INTEGER);
            
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    patient.setId(generatedKeys.getInt(1));
                    patientCache.put(patient.getId(), patient);
                    System.out.println("Patient " + patient.getName() + " added to DB and Cache.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public synchronized void updatePatient(Patient patient) {
        String sql = "UPDATE patient SET name=?, age=?, disease=?, visit_count=?, admission_duration_days=?, ward_id=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, patient.getName());
            pstmt.setInt(2, patient.getAge());
            pstmt.setString(3, patient.getDisease());
            pstmt.setInt(4, patient.getVisitCount());
            pstmt.setInt(5, patient.getAdmissionDurationDays());
            if (patient.getWardId() > 0) pstmt.setInt(6, patient.getWardId());
            else pstmt.setNull(6, java.sql.Types.INTEGER);
            pstmt.setInt(7, patient.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                patientCache.put(patient.getId(), patient);
                System.out.println("Patient " + patient.getId() + " updated in DB and Cache.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public synchronized void deletePatient(int id) {
        String sql = "DELETE FROM patient WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                patientCache.remove(id);
                System.out.println("Patient " + id + " deleted from DB and Cache.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
        return new Patient(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getInt("age"),
            rs.getString("disease"),
            rs.getInt("visit_count"),
            rs.getInt("admission_duration_days"),
            rs.getInt("ward_id")
        );
    }

    public Patient getPatientById(int id) {
        if (patientCache.containsKey(id)) {
            System.out.println("Cache Hit for Patient ID: " + id);
            return patientCache.get(id);
        }

        System.out.println("Cache Miss. Fetching from DB for Patient ID: " + id);
        String sql = "SELECT * FROM patient WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Patient patient = extractPatientFromResultSet(rs);
                    patientCache.put(patient.getId(), patient);
                    return patient;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Patient patient = extractPatientFromResultSet(rs);
                patients.add(patient);
                patientCache.put(patient.getId(), patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    public List<Patient> searchPatients(String keyword) {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patient WHERE id LIKE ? OR name LIKE ? OR disease LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Patient patient = extractPatientFromResultSet(rs);
                    patients.add(patient);
                    patientCache.put(patient.getId(), patient);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
}

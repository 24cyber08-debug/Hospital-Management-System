package com.hospital.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.hospital.model.Patient;
import com.hospital.util.DBConnection;

public class PatientDAO {

    // Using ConcurrentHashMap for thread-safe caching operations given the multithreading requirements
    private Map<Integer, Patient> patientCache = new ConcurrentHashMap<>();

    public synchronized void addPatient(Patient patient) {
        String sql = "INSERT INTO patient (name, age, disease) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, patient.getName());
            pstmt.setInt(2, patient.getAge());
            pstmt.setString(3, patient.getDisease());
            pstmt.executeUpdate();
            
            // Retrieve generated ID
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    patient.setId(generatedKeys.getInt(1));
                    // Update Cache
                    patientCache.put(patient.getId(), patient);
                    System.out.println("Patient " + patient.getName() + " added to DB and Cache.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public synchronized void updatePatient(Patient patient) {
        String sql = "UPDATE patient SET name=?, age=?, disease=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, patient.getName());
            pstmt.setInt(2, patient.getAge());
            pstmt.setString(3, patient.getDisease());
            pstmt.setInt(4, patient.getId());
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update Cache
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
                // Update Cache
                patientCache.remove(id);
                System.out.println("Patient " + id + " deleted from DB and Cache.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Patient getPatientById(int id) {
        // 1. Check Cache
        if (patientCache.containsKey(id)) {
            System.out.println("Cache Hit for Patient ID: " + id);
            return patientCache.get(id);
        }

        // 2. Fetch from DB if not in Cache
        System.out.println("Cache Miss. Fetching from DB for Patient ID: " + id);
        String sql = "SELECT * FROM patient WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Patient patient = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("disease")
                    );
                    // Add to cache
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
                Patient patient = new Patient(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("disease")
                );
                patients.add(patient);
                // Pre-warm the cache
                patientCache.put(patient.getId(), patient);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }
    
    // For search functionality by multiple fields implicitly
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
                    Patient patient = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("disease")
                    );
                    patients.add(patient);
                    patientCache.put(patient.getId(), patient);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return patients;
    }

    // New specific search functionality matching exact field
    public List<Patient> searchPatientsByCriteria(String criteria, String keyword) {
        List<Patient> patients = new ArrayList<>();
        String sql = "";
        
        if (criteria.equals("ID")) {
            sql = "SELECT * FROM patient WHERE id = ?";
        } else if (criteria.equals("Name")) {
            sql = "SELECT * FROM patient WHERE name LIKE ?";
            keyword = "%" + keyword + "%";
        } else if (criteria.equals("Disease")) {
            sql = "SELECT * FROM patient WHERE disease LIKE ?";
            keyword = "%" + keyword + "%";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            if (criteria.equals("ID")) {
                try {
                    pstmt.setInt(1, Integer.parseInt(keyword));
                } catch (NumberFormatException e) {
                    return patients; // Return empty if invalid ID
                }
            } else {
                pstmt.setString(1, keyword);
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Patient patient = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("disease")
                    );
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

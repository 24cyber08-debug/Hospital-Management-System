package model;

import java.util.ArrayList;
import java.util.List;

public class Prescription {
    private int id;
    private int patientId;
    private int doctorId;
    private String details;
    
    // Extraneous relation property to hold attached medications natively
    private List<Medication> medications;

    public Prescription() {
        this.medications = new ArrayList<>();
    }

    public Prescription(int id, int patientId, int doctorId, String details) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.details = details;
        this.medications = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public List<Medication> getMedications() { return medications; }
    public void setMedications(List<Medication> medications) { this.medications = medications; }
}

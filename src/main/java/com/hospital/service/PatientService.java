package com.hospital.service;

import com.hospital.dao.PatientDAO;
import java.util.List;
import com.hospital.model.Patient;

public class PatientService {

    private PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAO();
    }

    public void addPatient(Patient patient) {
        patientDAO.addPatient(patient);
    }

    public void updatePatient(Patient patient) {
        patientDAO.updatePatient(patient);
    }

    public void deletePatient(int id) {
        patientDAO.deletePatient(id);
    }

    public Patient getPatient(int id) {
        return patientDAO.getPatientById(id);
    }

    public List<Patient> getAllPatients() {
        return patientDAO.getAllPatients();
    }
    
    public List<Patient> searchPatients(String keyword) {
        return patientDAO.searchPatients(keyword);
    }

    public List<Patient> searchPatientsByCriteria(String criteria, String keyword) {
        return patientDAO.searchPatientsByCriteria(criteria, keyword);
    }

    /**
     * Simulates multiple fictional users trying to fetch/add patients concurrently.
     * Demonstrates multithreading and thread safety using synchronized DAO methods and ConcurrentHashMap.
     */
    public void simulateConcurrentAccess() {
        System.out.println("--- Starting Concurrent Access Simulation ---");
        
        // Thread 1: Add a patient
        Thread t1 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " is adding a patient.");
            Patient p = new Patient(0, "Alice Thread", 25, "Flu");
            patientDAO.addPatient(p);
        }, "Worker-1");

        // Thread 2: Fetch all patients
        Thread t2 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " is fetching all patients.");
            List<Patient> list = patientDAO.getAllPatients();
            System.out.println(Thread.currentThread().getName() + " fetched " + list.size() + " patients.");
        }, "Worker-2");

        // Thread 3: Fetch patient by ID 1 (should trigger cache logic)
        Thread t3 = new Thread(() -> {
            System.out.println(Thread.currentThread().getName() + " is fetching patient ID 1.");
            Patient p = patientDAO.getPatientById(1);
            System.out.println(Thread.currentThread().getName() + " got: " + (p != null ? p.getName() : "null"));
        }, "Worker-3");

        // Thread 4: Fetch patient by ID 1 AGAIN (should hit cache)
        Thread t4 = new Thread(() -> {
            try {
                // slight delay to ensure T3 populates cache if it was empty
                Thread.sleep(100); 
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            System.out.println(Thread.currentThread().getName() + " is fetching patient ID 1.");
            Patient p = patientDAO.getPatientById(1);
            System.out.println(Thread.currentThread().getName() + " got: " + (p != null ? p.getName() : "null"));
        }, "Worker-4");

        t1.start();
        t2.start();
        t3.start();
        t4.start();
        
        try {
            t1.join();
            t2.join();
            t3.join();
            t4.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("--- Concurrent Access Simulation Complete ---");
    }
}

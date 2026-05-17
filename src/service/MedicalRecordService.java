package service;

import dao.MedicalRecordDAO;
import java.util.List;
import model.Prescription;

public class MedicalRecordService {

    private MedicalRecordDAO medicalRecordDAO;

    public MedicalRecordService() {
        this.medicalRecordDAO = new MedicalRecordDAO();
    }

    public List<Prescription> getPrescriptionsForPatient(int patientId) {
        return medicalRecordDAO.getPrescriptionsForPatient(patientId);
    }

    public int addPrescription(Prescription p) {
        return medicalRecordDAO.addPrescription(p);
    }
}

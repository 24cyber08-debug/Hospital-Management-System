package service;

import dao.DoctorDAO;
import java.util.List;
import model.Doctor;

public class DoctorService {

    private DoctorDAO doctorDAO;

    public DoctorService() {
        this.doctorDAO = new DoctorDAO();
    }

    public void addDoctor(Doctor doctor) {
        doctorDAO.addDoctor(doctor);
    }

    public void updateDoctor(Doctor doctor) {
        doctorDAO.updateDoctor(doctor);
    }

    public void deleteDoctor(int id) {
        doctorDAO.deleteDoctor(id);
    }

    public List<Doctor> getAllDoctors() {
        return doctorDAO.getAllDoctors();
    }
}

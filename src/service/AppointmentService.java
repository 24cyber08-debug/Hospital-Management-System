package service;

import dao.AppointmentDAO;
import model.Appointment;
import java.util.List;

public class AppointmentService {
    private AppointmentDAO dao;

    public AppointmentService() {
        this.dao = new AppointmentDAO();
    }

    public void addAppointment(Appointment appt) {
        dao.addAppointment(appt);
    }

    public List<Appointment> getAllAppointments() {
        return dao.getAllAppointments();
    }

    public void updateStatus(int id, String status) {
        dao.updateAppointmentStatus(id, status);
    }
}

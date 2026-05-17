package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Doctor;
import model.Medication;
import model.Prescription;
import service.DoctorService;
import service.MedicalRecordService;

public class AddPrescriptionDialog extends JDialog {

    private int patientId;
    private String patientName;
    private MedicalRecordService medicalRecordService;
    private DoctorService doctorService;

    private JComboBox<DoctorItem> doctorCombo;
    private JTextArea detailsArea;
    private JTextField medNameField, dosageField;
    private JPanel medsPanel;
    private Prescription currentPrescription;

    public AddPrescriptionDialog(Frame parent, int patientId, String patientName) {
        super(parent, "Write Prescription", true);
        this.patientId = patientId;
        this.patientName = patientName;
        this.medicalRecordService = new MedicalRecordService();
        this.doctorService = new DoctorService();
        this.currentPrescription = new Prescription();
        
        setSize(550, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Target Patient
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Patient: "), gbc);
        gbc.gridx = 1; 
        JLabel patLbl = new JLabel(patientName + " (ID: " + patientId + ")");
        patLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(patLbl, gbc);

        // Assign Doctor
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Doctor: "), gbc);
        doctorCombo = new JComboBox<>();
        List<Doctor> doctors = doctorService.getAllDoctors();
        for (Doctor d : doctors) {
            doctorCombo.addItem(new DoctorItem(d.getId(), d.getName() + " (" + d.getSpecialization() + ")"));
        }
        gbc.gridx = 1;
        formPanel.add(doctorCombo, gbc);

        // Details
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Diagnosis / Notes: "), gbc);
        detailsArea = new JTextArea(4, 20);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(detailsArea), gbc);

        // Add Medical Table/List
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(new JSeparator(), gbc);

        gbc.gridy = 4;
        JLabel medTitle = new JLabel("Add Medications");
        medTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        formPanel.add(medTitle, gbc);

        gbc.gridy = 5; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Drug Name:"), gbc);
        medNameField = new JTextField();
        gbc.gridx = 1; 
        formPanel.add(medNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Dosage:"), gbc);
        dosageField = new JTextField();
        gbc.gridx = 1; 
        formPanel.add(dosageField, gbc);

        gbc.gridx = 1; gbc.gridy = 7;
        JButton addMedBtn = new JButton("Add Medication to List");
        formPanel.add(addMedBtn, gbc);

        // Display area for added meds
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2;
        medsPanel = new JPanel();
        medsPanel.setLayout(new BoxLayout(medsPanel, BoxLayout.Y_AXIS));
        JScrollPane medsScroll = new JScrollPane(medsPanel);
        medsScroll.setPreferredSize(new Dimension(500, 100));
        formPanel.add(medsScroll, gbc);

        addMedBtn.addActionListener(e -> {
            String name = medNameField.getText().trim();
            String dosage = dosageField.getText().trim();
            if(!name.isEmpty()) {
                currentPrescription.getMedications().add(new Medication(0, 0, name, dosage));
                medsPanel.add(new JLabel("• " + name + " (" + dosage + ")"));
                medsPanel.revalidate();
                medsPanel.repaint();
                medNameField.setText("");
                dosageField.setText("");
            }
        });

        add(formPanel, BorderLayout.CENTER);

        // Save Button
        JPanel bottomPanel = new JPanel();
        JButton saveBtn = new JButton("Save & Finalize Prescription");
        saveBtn.setBackground(new Color(46, 204, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setOpaque(true);
        saveBtn.setBorderPainted(false);
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        saveBtn.addActionListener(e -> {
            if (doctorCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Select a Doctor first.");
                return;
            }
            if (detailsArea.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter diagnosis notes.");
                return;
            }
            DoctorItem selectedDoc = (DoctorItem) doctorCombo.getSelectedItem();
            currentPrescription.setPatientId(patientId);
            currentPrescription.setDoctorId(selectedDoc.id);
            currentPrescription.setDetails(detailsArea.getText().trim());

            int presId = medicalRecordService.addPrescription(currentPrescription);
            if(presId != -1) {
                JOptionPane.showMessageDialog(this, "Prescription successfully entered into Database!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error saving prescription.", "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        bottomPanel.add(saveBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // Helper Wrapper class for JComboBox
    class DoctorItem {
        int id;
        String display;
        public DoctorItem(int id, String display) { this.id = id; this.display = display; }
        @Override public String toString() { return display; }
    }
}

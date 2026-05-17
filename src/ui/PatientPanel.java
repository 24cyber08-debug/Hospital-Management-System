package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Medication;
import model.Patient;
import model.Prescription;
import model.Ward;
import service.MedicalRecordService;
import service.PatientService;
import service.WardService;
import model.User;

public class PatientPanel extends JPanel {

    private PatientService patientService;
    private MedicalRecordService medicalRecordService;
    private WardService wardService;
    
    private JTextField idField, nameField, ageField, diseaseField;
    private JTextField visitCountField, durationField, searchField;
    private JComboBox<WardItem> wardCombo;
    
    private JButton addBtn, updateBtn, deleteBtn, searchBtn, refreshBtn, clearBtn, historyBtn, writePresBtn;
    private JTable patientTable;
    private DefaultTableModel tableModel;

    private final Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    private final Color btnColor = new Color(52, 152, 219);
    private final Color dangerColor = new Color(231, 76, 60);

    public PatientPanel(User loggedInUser) {
        patientService = new PatientService();
        medicalRecordService = new MedicalRecordService();
        wardService = new WardService();
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- TOP PANEL (Form Input) ---
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 15));
        TitledBorder formBorder = BorderFactory.createTitledBorder(" Patient Information ");
        formBorder.setTitleFont(boldFont);
        formPanel.setBorder(BorderFactory.createCompoundBorder(formBorder, BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        formPanel.add(createLabel("ID (Auto):"));
        idField = createTextField();
        idField.setEditable(false);
        formPanel.add(idField);

        formPanel.add(createLabel("Patient Name:"));
        nameField = createTextField();
        formPanel.add(nameField);

        formPanel.add(createLabel("Age:"));
        ageField = createTextField();
        formPanel.add(ageField);

        formPanel.add(createLabel("Diagnosis / Disease:"));
        diseaseField = createTextField();
        formPanel.add(diseaseField);

        formPanel.add(createLabel("Visit Count:"));
        visitCountField = createTextField();
        visitCountField.setText("1");
        formPanel.add(visitCountField);

        formPanel.add(createLabel("Admission (Days):"));
        durationField = createTextField();
        durationField.setText("0");
        formPanel.add(durationField);
        
        formPanel.add(createLabel("Ward Assigned:"));
        wardCombo = new JComboBox<>();
        wardCombo.setFont(regularFont);
        formPanel.add(wardCombo);
        
        // Blank filler to complete grid
        formPanel.add(new JLabel("")); 

        populateWardDropdown();

        // --- MIDDLE PANEL (Buttons & Search) ---
        JPanel actionContainer = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        addBtn = createButton("Add Record", btnColor);
        updateBtn = createButton("Update Record", new Color(46, 204, 113));
        deleteBtn = createButton("Delete Record", dangerColor);
        clearBtn = createButton("Clear Form", Color.GRAY);
        row1.add(addBtn); row1.add(updateBtn); row1.add(deleteBtn); row1.add(clearBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        historyBtn = createButton("Medical History", new Color(243, 156, 18));
        historyBtn.setPreferredSize(new Dimension(160, 35));
        writePresBtn = createButton("Write Prescription", new Color(142, 68, 173));
        writePresBtn.setPreferredSize(new Dimension(170, 35));
        row2.add(historyBtn); row2.add(writePresBtn);
        
        buttonPanel.add(row1);
        buttonPanel.add(row2);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        searchField = createTextField();
        searchField.setPreferredSize(new Dimension(150, 30));
        searchBtn = createButton("Search", btnColor);
        refreshBtn = createButton("Refresh Grid", new Color(155, 89, 182));
        searchPanel.add(new JLabel("Keyword:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);

        actionContainer.add(buttonPanel, BorderLayout.WEST);
        actionContainer.add(searchPanel, BorderLayout.EAST);
        actionContainer.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        // --- BOTTOM PANEL (Table) ---
        tableModel = new DefaultTableModel(new String[]{"ID", "Full Name", "Age", "Disease", "Visits", "Admission Days", "Ward ID"}, 0);
        patientTable = new JTable(tableModel);
        patientTable.setFont(regularFont);
        patientTable.setRowHeight(30);
        
        JTableHeader tableHeader = patientTable.getTableHeader();
        tableHeader.setFont(boldFont);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        patientTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        patientTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        patientTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        patientTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        patientTable.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(patientTable);
        TitledBorder tableBorder = BorderFactory.createTitledBorder(" Database Records ");
        tableBorder.setTitleFont(boldFont);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(tableBorder, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(formPanel, BorderLayout.NORTH);
        topContainer.add(actionContainer, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Role-Based Access Control
        if (!loggedInUser.getRole().equalsIgnoreCase("admin")) {
            deleteBtn.setVisible(false);
        }

        initListeners();
        refreshTable();
    }
    
    private void populateWardDropdown() {
        wardCombo.removeAllItems();
        wardCombo.addItem(new WardItem(0, "-- None --")); // Option for no ward
        List<Ward> wards = wardService.getAllWards();
        for (Ward w : wards) {
            wardCombo.addItem(new WardItem(w.getId(), w.getType()));
        }
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(boldFont);
        return label;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(regularFont);
        return tf;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(boldFont);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 35));
        return btn;
    }

    private void initListeners() {
        clearBtn.addActionListener(e -> clearFields());

        addBtn.addActionListener(e -> {
            try {
                WardItem selectedWard = (WardItem) wardCombo.getSelectedItem();
                Patient newPatient = new Patient(
                    0, 
                    nameField.getText(), 
                    Integer.parseInt(ageField.getText()), 
                    diseaseField.getText(),
                    Integer.parseInt(visitCountField.getText()),
                    Integer.parseInt(durationField.getText()),
                    selectedWard != null ? selectedWard.id : 0
                );
                patientService.addPatient(newPatient);
                JOptionPane.showMessageDialog(this, "Patient added successfully!");
                clearFields();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for Age, Visits, and Duration.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        updateBtn.addActionListener(e -> {
            try {
                WardItem selectedWard = (WardItem) wardCombo.getSelectedItem();
                Patient updatePatient = new Patient(
                    Integer.parseInt(idField.getText()), 
                    nameField.getText(), 
                    Integer.parseInt(ageField.getText()), 
                    diseaseField.getText(),
                    Integer.parseInt(visitCountField.getText()),
                    Integer.parseInt(durationField.getText()),
                    selectedWard != null ? selectedWard.id : 0
                );
                patientService.updatePatient(updatePatient);
                JOptionPane.showMessageDialog(this, "Patient updated successfully!");
                clearFields();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Select a patient first to update.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(idField.getText());
                patientService.deletePatient(id);
                JOptionPane.showMessageDialog(this, "Patient deleted successfully!");
                clearFields();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Select a patient first to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText();
            if(!keyword.isEmpty()) {
                populateTable(patientService.searchPatients(keyword));
            } else {
                refreshTable();
            }
        });
        
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            populateWardDropdown(); // Refresh wards if new ones are added
            refreshTable();
        });

        historyBtn.addActionListener(e -> {
            String idStr = idField.getText();
            if(idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a patient from the table first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int pId = Integer.parseInt(idStr);
            List<Prescription> history = medicalRecordService.getPrescriptionsForPatient(pId);
            showMedicalHistoryDialog(history, nameField.getText());
        });
        
        writePresBtn.addActionListener(e -> {
            String idStr = idField.getText();
            if(idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a patient from the table first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int pId = Integer.parseInt(idStr);
            AddPrescriptionDialog dialog = new AddPrescriptionDialog((Frame) SwingUtilities.getWindowAncestor(this), pId, nameField.getText());
            dialog.setVisible(true);
        });

        patientTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && patientTable.getSelectedRow() != -1) {
                int selectedRow = patientTable.getSelectedRow();
                idField.setText(tableModel.getValueAt(selectedRow, 0).toString());
                nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                ageField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                diseaseField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                visitCountField.setText(tableModel.getValueAt(selectedRow, 4).toString());
                durationField.setText(tableModel.getValueAt(selectedRow, 5).toString());
                
                String wardVal = tableModel.getValueAt(selectedRow, 6) != null ? tableModel.getValueAt(selectedRow, 6).toString() : "0";
                int targetWardId = Integer.parseInt(wardVal);
                
                for(int i=0; i<wardCombo.getItemCount(); i++) {
                    if(wardCombo.getItemAt(i).id == targetWardId) {
                        wardCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
    }

    private void showMedicalHistoryDialog(List<Prescription> history, String patientName) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Medical History: " + patientName, true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        area.setMargin(new Insets(10, 10, 10, 10));

        if (history.isEmpty()) {
            area.setText("No medical records or prescriptions found for " + patientName);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("===== MEDICAL HISTORY & PRESCRIPTIONS =====\n\n");
            for (Prescription p : history) {
                sb.append("Prescription ID: ").append(p.getId())
                  .append(" | Assigned by Doctor ID: ").append(p.getDoctorId()).append("\n");
                sb.append("Details: ").append(p.getDetails()).append("\n");
                sb.append("Medications:\n");
                if (p.getMedications().isEmpty()) {
                    sb.append("   - No specific medications assigned.\n");
                } else {
                    for (Medication m : p.getMedications()) {
                        sb.append("   - ").append(m.getMedicationName()).append(" (").append(m.getDosage()).append(")\n");
                    }
                }
                sb.append("--------------------------------------------------\n");
            }
            area.setText(sb.toString());
        }

        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel();
        bottom.add(closeBtn);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void refreshTable() {
        List<Patient> list = patientService.getAllPatients();
        populateTable(list);
    }

    private void populateTable(List<Patient> list) {
        tableModel.setRowCount(0); 
        if (list != null) {
            for (Patient p : list) {
                tableModel.addRow(new Object[]{
                    p.getId(), p.getName(), p.getAge(), p.getDisease(), 
                    p.getVisitCount(), p.getAdmissionDurationDays(), p.getWardId()
                });
            }
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        diseaseField.setText("");
        visitCountField.setText("1");
        durationField.setText("0");
        wardCombo.setSelectedIndex(0);
    }
    
    class WardItem {
        int id;
        String name;
        public WardItem(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return name; }
    }
}

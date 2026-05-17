package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Appointment;
import service.AppointmentService;
import model.User;

public class AppointmentPanel extends JPanel {
    private AppointmentService appointmentService;
    private JTextField patIdField, docIdField, dateField;
    private JComboBox<String> statusCombo;
    private JButton addBtn, updateBtn, clearBtn;
    private JTable apptTable;
    private DefaultTableModel tableModel;

    private final Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font boldFont = new Font("Segoe UI", Font.BOLD, 14);
    
    private int selectedId = -1;

    public AppointmentPanel(User loggedInUser) {
        appointmentService = new AppointmentService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 15));
        TitledBorder formBorder = BorderFactory.createTitledBorder(" Book / Update Appointment ");
        formBorder.setTitleFont(boldFont);
        formPanel.setBorder(BorderFactory.createCompoundBorder(formBorder, BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        formPanel.add(new JLabel("Patient ID:"));
        patIdField = new JTextField();
        formPanel.add(patIdField);

        formPanel.add(new JLabel("Doctor ID:"));
        docIdField = new JTextField();
        formPanel.add(docIdField);

        formPanel.add(new JLabel("Appointment Date (e.g. 2026-05-12):"));
        dateField = new JTextField();
        formPanel.add(dateField);

        formPanel.add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(new String[]{"Scheduled", "Completed", "Cancelled"});
        formPanel.add(statusCombo);

        // Action Panel
        JPanel actionContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        addBtn = createButton("Book Appointment", new Color(52, 152, 219));
        updateBtn = createButton("Update Status", new Color(46, 204, 113));
        clearBtn = createButton("Clear Form", Color.GRAY);
        
        actionContainer.add(addBtn);
        actionContainer.add(updateBtn);
        actionContainer.add(clearBtn);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"Appt ID", "Patient ID", "Doctor ID", "Date", "Status"}, 0);
        apptTable = new JTable(tableModel);
        apptTable.setFont(regularFont);
        apptTable.setRowHeight(30);
        
        JTableHeader tableHeader = apptTable.getTableHeader();
        tableHeader.setFont(boldFont);
        
        JScrollPane scrollPane = new JScrollPane(apptTable);
        TitledBorder tableBorder = BorderFactory.createTitledBorder(" Scheduled Appointments ");
        tableBorder.setTitleFont(boldFont);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(tableBorder, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Layout Assembly
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(formPanel, BorderLayout.NORTH);
        topContainer.add(actionContainer, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Listeners
        initListeners();
        refreshTable();
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(boldFont);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        return btn;
    }

    private void initListeners() {
        clearBtn.addActionListener(e -> clearFields());

        addBtn.addActionListener(e -> {
            try {
                Appointment appt = new Appointment(
                    0,
                    Integer.parseInt(patIdField.getText()),
                    Integer.parseInt(docIdField.getText()),
                    dateField.getText(),
                    statusCombo.getSelectedItem().toString()
                );
                appointmentService.addAppointment(appt);
                JOptionPane.showMessageDialog(this, "Appointment Booked!");
                clearFields();
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please check ID formatting.");
            }
        });

        updateBtn.addActionListener(e -> {
            if (selectedId != -1) {
                appointmentService.updateStatus(selectedId, statusCombo.getSelectedItem().toString());
                JOptionPane.showMessageDialog(this, "Status Updated!");
                clearFields();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Select an appointment from the table.");
            }
        });

        apptTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && apptTable.getSelectedRow() != -1) {
                int r = apptTable.getSelectedRow();
                selectedId = Integer.parseInt(tableModel.getValueAt(r, 0).toString());
                patIdField.setText(tableModel.getValueAt(r, 1).toString());
                docIdField.setText(tableModel.getValueAt(r, 2).toString());
                dateField.setText(tableModel.getValueAt(r, 3).toString());
                statusCombo.setSelectedItem(tableModel.getValueAt(r, 4).toString());
            }
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Appointment> list = appointmentService.getAllAppointments();
        for (Appointment a : list) {
            tableModel.addRow(new Object[]{a.getId(), a.getPatientId(), a.getDoctorId(), a.getAppointmentDate(), a.getStatus()});
        }
    }

    private void clearFields() {
        selectedId = -1;
        patIdField.setText("");
        docIdField.setText("");
        dateField.setText("");
        statusCombo.setSelectedIndex(0);
    }
}

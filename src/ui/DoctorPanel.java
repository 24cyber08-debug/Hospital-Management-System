package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Doctor;
import service.DoctorService;
import model.User;

public class DoctorPanel extends JPanel {

    private DoctorService doctorService;
    private JTextField idField, nameField, specField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;
    private JTable doctorTable;
    private DefaultTableModel tableModel;

    private final Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font boldFont = new Font("Segoe UI", Font.BOLD, 14);

    public DoctorPanel(User loggedInUser) {
        doctorService = new DoctorService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 15));
        TitledBorder formBorder = BorderFactory.createTitledBorder(" Manage Doctors ");
        formBorder.setTitleFont(boldFont);
        formPanel.setBorder(BorderFactory.createCompoundBorder(formBorder, BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        formPanel.add(new JLabel("ID (Auto):"));
        idField = new JTextField();
        idField.setEditable(false);
        formPanel.add(idField);

        formPanel.add(new JLabel("Doctor Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);

        formPanel.add(new JLabel("Specialization:"));
        specField = new JTextField();
        formPanel.add(specField);

        // Action Panel
        JPanel actionContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        addBtn = createButton("Add Doctor", new Color(52, 152, 219));
        updateBtn = createButton("Update", new Color(46, 204, 113));
        deleteBtn = createButton("Delete", new Color(231, 76, 60));
        clearBtn = createButton("Clear Form", Color.GRAY);
        
        actionContainer.add(addBtn);
        actionContainer.add(updateBtn);
        actionContainer.add(deleteBtn);
        actionContainer.add(clearBtn);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Specialization"}, 0);
        doctorTable = new JTable(tableModel);
        doctorTable.setFont(regularFont);
        doctorTable.setRowHeight(30);
        
        JTableHeader tableHeader = doctorTable.getTableHeader();
        tableHeader.setFont(boldFont);
        
        JScrollPane scrollPane = new JScrollPane(doctorTable);
        TitledBorder tableBorder = BorderFactory.createTitledBorder(" Roster Directory ");
        tableBorder.setTitleFont(boldFont);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(tableBorder, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Layout Assembly
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(formPanel, BorderLayout.NORTH);
        topContainer.add(actionContainer, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Role-Based Access Control
        if (!loggedInUser.getRole().equalsIgnoreCase("admin")) {
            deleteBtn.setVisible(false);
        }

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
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void initListeners() {
        clearBtn.addActionListener(e -> clearFields());

        addBtn.addActionListener(e -> {
            Doctor d = new Doctor(0, nameField.getText(), specField.getText());
            doctorService.addDoctor(d);
            JOptionPane.showMessageDialog(this, "Doctor Added.");
            clearFields();
            refreshTable();
        });

        updateBtn.addActionListener(e -> {
            try {
                Doctor d = new Doctor(Integer.parseInt(idField.getText()), nameField.getText(), specField.getText());
                doctorService.updateDoctor(d);
                JOptionPane.showMessageDialog(this, "Doctor Updated.");
                clearFields();
                refreshTable();
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Select a doctor."); }
        });

        deleteBtn.addActionListener(e -> {
            try {
                doctorService.deleteDoctor(Integer.parseInt(idField.getText()));
                JOptionPane.showMessageDialog(this, "Doctor Deleted.");
                clearFields();
                refreshTable();
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Select a doctor."); }
        });

        doctorTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && doctorTable.getSelectedRow() != -1) {
                int r = doctorTable.getSelectedRow();
                idField.setText(tableModel.getValueAt(r, 0).toString());
                nameField.setText(tableModel.getValueAt(r, 1).toString());
                specField.setText(tableModel.getValueAt(r, 2).toString());
            }
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Doctor> list = doctorService.getAllDoctors();
        for (Doctor d : list) {
            tableModel.addRow(new Object[]{d.getId(), d.getName(), d.getSpecialization()});
        }
    }

    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        specField.setText("");
    }
}

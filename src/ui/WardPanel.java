package ui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Ward;
import service.WardService;
import model.User;

public class WardPanel extends JPanel {

    private WardService wardService;
    private JTextField idField, typeField;
    private JButton addBtn, updateBtn, deleteBtn, clearBtn;
    private JTable wardTable;
    private DefaultTableModel tableModel;

    private final Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font boldFont = new Font("Segoe UI", Font.BOLD, 14);

    public WardPanel(User loggedInUser) {
        wardService = new WardService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        TitledBorder formBorder = BorderFactory.createTitledBorder(" Manage Wards ");
        formBorder.setTitleFont(boldFont);
        formPanel.setBorder(BorderFactory.createCompoundBorder(formBorder, BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        formPanel.add(new JLabel("Ward ID (Auto):"));
        idField = new JTextField();
        idField.setEditable(false);
        formPanel.add(idField);

        formPanel.add(new JLabel("Ward Type:"));
        typeField = new JTextField();
        formPanel.add(typeField);

        // Buttons
        JPanel actionContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        addBtn = createButton("Add Ward", new Color(52, 152, 219));
        updateBtn = createButton("Update", new Color(46, 204, 113));
        deleteBtn = createButton("Delete", new Color(231, 76, 60));
        clearBtn = createButton("Clear Form", Color.GRAY);
        
        actionContainer.add(addBtn);
        actionContainer.add(updateBtn);
        actionContainer.add(deleteBtn);
        actionContainer.add(clearBtn);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Ward Type"}, 0);
        wardTable = new JTable(tableModel);
        wardTable.setFont(regularFont);
        wardTable.setRowHeight(30);
        
        JTableHeader tableHeader = wardTable.getTableHeader();
        tableHeader.setFont(boldFont);
        
        JScrollPane scrollPane = new JScrollPane(wardTable);
        TitledBorder tableBorder = BorderFactory.createTitledBorder(" Active Wards ");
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
            Ward w = new Ward(0, typeField.getText());
            wardService.addWard(w);
            JOptionPane.showMessageDialog(this, "Ward Added.");
            clearFields();
            refreshTable();
        });

        updateBtn.addActionListener(e -> {
            try {
                Ward w = new Ward(Integer.parseInt(idField.getText()), typeField.getText());
                wardService.updateWard(w);
                JOptionPane.showMessageDialog(this, "Ward Updated.");
                clearFields();
                refreshTable();
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Select a ward."); }
        });

        deleteBtn.addActionListener(e -> {
            try {
                wardService.deleteWard(Integer.parseInt(idField.getText()));
                JOptionPane.showMessageDialog(this, "Ward Deleted.");
                clearFields();
                refreshTable();
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, "Select a ward."); }
        });

        wardTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && wardTable.getSelectedRow() != -1) {
                int r = wardTable.getSelectedRow();
                idField.setText(tableModel.getValueAt(r, 0).toString());
                typeField.setText(tableModel.getValueAt(r, 1).toString());
            }
        });
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Ward> list = wardService.getAllWards();
        for (Ward w : list) {
            tableModel.addRow(new Object[]{w.getId(), w.getType()});
        }
    }

    private void clearFields() {
        idField.setText("");
        typeField.setText("");
    }
}

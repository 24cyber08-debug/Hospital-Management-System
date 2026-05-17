package ui;

import java.awt.*;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Invoice;
import service.InvoiceService;
import model.User;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Element;
import com.itextpdf.text.BaseColor;

public class InvoicePanel extends JPanel {

    private InvoiceService invoiceService;
    private JTextField patIdField, amountField;
    private JButton createBtn, pdfBtn, viewSummaryBtn;
    private JTable invoiceTable;
    private DefaultTableModel tableModel;

    private final Font regularFont = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font boldFont = new Font("Segoe UI", Font.BOLD, 14);

    public InvoicePanel(User loggedInUser) {
        invoiceService = new InvoiceService();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        TitledBorder formBorder = BorderFactory.createTitledBorder(" Create / View Invoices ");
        formBorder.setTitleFont(boldFont);
        formPanel.setBorder(BorderFactory.createCompoundBorder(formBorder, BorderFactory.createEmptyBorder(10, 20, 10, 20)));

        formPanel.add(new JLabel("Patient ID:"));
        patIdField = new JTextField();
        formPanel.add(patIdField);

        formPanel.add(new JLabel("Total Amount ($):"));
        amountField = new JTextField();
        formPanel.add(amountField);

        // Action Panel
        JPanel actionContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        createBtn = createButton("Save Invoice", new Color(46, 204, 113));
        pdfBtn = createButton("Generate PDF", new Color(231, 76, 60));
        viewSummaryBtn = createButton("View Summary", new Color(155, 89, 182));
        
        actionContainer.add(createBtn);
        actionContainer.add(pdfBtn);
        actionContainer.add(viewSummaryBtn);

        // Table Panel
        tableModel = new DefaultTableModel(new String[]{"Invoice ID", "Patient ID", "Amount ($)", "Date Included"}, 0);
        invoiceTable = new JTable(tableModel);
        invoiceTable.setFont(regularFont);
        invoiceTable.setRowHeight(30);
        
        JTableHeader tableHeader = invoiceTable.getTableHeader();
        tableHeader.setFont(boldFont);
        
        JScrollPane scrollPane = new JScrollPane(invoiceTable);
        TitledBorder tableBorder = BorderFactory.createTitledBorder(" Billing Directory ");
        tableBorder.setTitleFont(boldFont);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(tableBorder, BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        // Layout Assembly
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(formPanel, BorderLayout.NORTH);
        topContainer.add(actionContainer, BorderLayout.CENTER);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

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
        createBtn.addActionListener(e -> {
            try {
                String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                Invoice inv = new Invoice(
                    0, 
                    Integer.parseInt(patIdField.getText()), 
                    Double.parseDouble(amountField.getText()), 
                    date
                );
                invoiceService.addInvoice(inv);
                JOptionPane.showMessageDialog(this, "Invoice Saved to DB.");
                patIdField.setText("");
                amountField.setText("");
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error in inputs.");
            }
        });

        pdfBtn.addActionListener(e -> {
            int row = invoiceTable.getSelectedRow();
            if (row != -1) {
                generatePDF(
                    tableModel.getValueAt(row, 0).toString(), 
                    tableModel.getValueAt(row, 1).toString(),
                    tableModel.getValueAt(row, 2).toString(),
                    tableModel.getValueAt(row, 3).toString()
                );
            } else {
                JOptionPane.showMessageDialog(this, "Select an invoice from the table first.");
            }
        });

        viewSummaryBtn.addActionListener(e -> {
            int row = invoiceTable.getSelectedRow();
            if (row != -1) {
                String id = tableModel.getValueAt(row, 0).toString();
                String pId = tableModel.getValueAt(row, 1).toString();
                String amt = tableModel.getValueAt(row, 2).toString();
                String date = tableModel.getValueAt(row, 3).toString();

                String summary = "===============================\n"
                               + "       HOSPITAL BILL RECEIPT\n"
                               + "===============================\n\n"
                               + "Invoice ID:   " + id + "\n"
                               + "Patient ID:   " + pId + "\n"
                               + "Date Issued:  " + date + "\n"
                               + "Total Amount: $" + amt + "\n\n"
                               + "Status: Paid    \n"
                               + "===============================";
                               
                JOptionPane.showMessageDialog(this, summary, "Billing Summary", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Select an invoice from the table first.");
            }
        });
    }

    private void generatePDF(String invId, String patId, String amount, String date) {
        try {
            String filename = "invoice_" + invId + ".pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filename));
            document.open();

            com.itextpdf.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLUE);
            Paragraph title = new Paragraph("Hospital Medical Bill", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Invoice ID: " + invId));
            document.add(new Paragraph("Patient ID: " + patId));
            document.add(new Paragraph("Date Issued: " + date));
            document.add(new Paragraph("Total Amount Due: $" + amount));
            document.add(new Paragraph("\n\nThank you for trusting our services."));

            document.close();
            JOptionPane.showMessageDialog(this, "PDF Generated: " + filename);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating PDF.");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Invoice> list = invoiceService.getAllInvoices();
        for (Invoice i : list) {
            tableModel.addRow(new Object[]{i.getId(), i.getPatientId(), i.getTotalAmount(), i.getDateIssued()});
        }
    }
}

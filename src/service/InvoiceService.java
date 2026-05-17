package service;

import dao.InvoiceDAO;
import model.Invoice;
import java.util.List;

public class InvoiceService {
    private InvoiceDAO dao;

    public InvoiceService() {
        this.dao = new InvoiceDAO();
    }

    public void addInvoice(Invoice inv) {
        dao.addInvoice(inv);
    }

    public List<Invoice> getAllInvoices() {
        return dao.getAllInvoices();
    }
}

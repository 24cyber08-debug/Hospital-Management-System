package model;

public class Invoice {
    private int id;
    private int patientId;
    private double totalAmount;
    private String dateIssued;

    public Invoice(int id, int patientId, double totalAmount, String dateIssued) {
        this.id = id;
        this.patientId = patientId;
        this.totalAmount = totalAmount;
        this.dateIssued = dateIssued;
    }

    public int getId() { return id; }
    public int getPatientId() { return patientId; }
    public double getTotalAmount() { return totalAmount; }
    public String getDateIssued() { return dateIssued; }
}

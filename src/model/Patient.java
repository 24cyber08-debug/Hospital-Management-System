package model;

public class Patient {
    private int id;
    private String name;
    private int age;
    private String disease;
    private int visitCount;
    private int admissionDurationDays;
    private int wardId;

    public Patient() {}

    public Patient(int id, String name, int age, String disease, int visitCount, int admissionDurationDays, int wardId) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.disease = disease;
        this.visitCount = visitCount;
        this.admissionDurationDays = admissionDurationDays;
        this.wardId = wardId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    
    public String getDisease() { return disease; }
    public void setDisease(String disease) { this.disease = disease; }

    public int getVisitCount() { return visitCount; }
    public void setVisitCount(int visitCount) { this.visitCount = visitCount; }

    public int getAdmissionDurationDays() { return admissionDurationDays; }
    public void setAdmissionDurationDays(int admissionDurationDays) { this.admissionDurationDays = admissionDurationDays; }

    public int getWardId() { return wardId; }
    public void setWardId(int wardId) { this.wardId = wardId; }

    @Override
    public String toString() {
        return "Patient [id=" + id + ", name=" + name + ", age=" + age + ", disease=" + disease + 
               ", visitCount=" + visitCount + ", admissionDurationDays=" + admissionDurationDays + ", wardId=" + wardId + "]";
    }
}

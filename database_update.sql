USE hospital_db;

-- Add new columns to Patient
ALTER TABLE patient ADD COLUMN visit_count INT DEFAULT 1;
ALTER TABLE patient ADD COLUMN admission_duration_days INT DEFAULT 0;

-- Create Prescription Table
CREATE TABLE IF NOT EXISTS prescription (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT,
    doctor_id INT,
    details TEXT,
    FOREIGN KEY (patient_id) REFERENCES patient(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctor(id) ON DELETE CASCADE
);

-- Create Medication Table
CREATE TABLE IF NOT EXISTS medication (
    id INT AUTO_INCREMENT PRIMARY KEY,
    prescription_id INT,
    medication_name VARCHAR(100),
    dosage VARCHAR(100),
    FOREIGN KEY (prescription_id) REFERENCES prescription(id) ON DELETE CASCADE
);

-- Insert dummy prescriptions for testing
INSERT INTO prescription (patient_id, doctor_id, details) VALUES 
(1, 1, 'Routine heart checkup. Advised rest.'),
(2, 2, 'Severe migraine attack.');

-- Insert dummy medications
INSERT INTO medication (prescription_id, medication_name, dosage) VALUES 
(1, 'Aspirin', '100mg daily'),
(1, 'Atorvastatin', '20mg at night'),
(2, 'Ibuprofen', '400mg twice a day');

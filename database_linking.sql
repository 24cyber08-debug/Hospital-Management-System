USE hospital_db;

-- Add ward linking
ALTER TABLE patient ADD COLUMN ward_id INT DEFAULT NULL;
-- Optional: Add Foreign Key constraint (Assuming ward engine is compatible)
ALTER TABLE patient ADD CONSTRAINT fk_patient_ward FOREIGN KEY (ward_id) REFERENCES ward(id) ON DELETE SET NULL;

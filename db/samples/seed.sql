-- Sample donors and patients
INSERT INTO donor(donor_id, first_name, last_name, blood_type, phone, email, date_of_birth, gender, last_donation, eligibility)
VALUES (donor_seq.NEXTVAL, 'Arif', 'Hossain', 'O+', '+8801XXXXXXXXX', 'arif@example.com', DATE '1998-02-10', 'M', NULL, 'Y');

INSERT INTO donor(donor_id, first_name, last_name, blood_type, phone, email, date_of_birth, gender, last_donation, eligibility)
VALUES (donor_seq.NEXTVAL, 'Nusrat', 'Jahan', 'A+', '+8801XXXXXXXXY', 'nusrat@example.com', DATE '2001-05-21', 'F', NULL, 'Y');

INSERT INTO patient(patient_id, first_name, last_name, blood_type, phone, email)
VALUES (patient_seq.NEXTVAL, 'Rahim', 'Uddin', 'A+', '+8801YYYYYYYY', 'rahim@example.com');

COMMIT;

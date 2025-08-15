package com.iut.bbms.dao;

import com.iut.bbms.model.Patient;
import java.sql.SQLException;
import java.util.List;

public interface PatientDao {
    long create(Patient p) throws SQLException;
    Patient findById(long id) throws SQLException;
    List<Patient> findAll() throws SQLException;
    void update(Patient p) throws SQLException;
    void delete(long id) throws SQLException;
}

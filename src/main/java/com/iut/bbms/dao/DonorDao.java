package com.iut.bbms.dao;

import com.iut.bbms.model.Donor;
import java.sql.SQLException;
import java.util.List;

public interface DonorDao {
    long create(Donor d) throws SQLException;
    Donor findById(long id) throws SQLException;
    List<Donor> findAll() throws SQLException;
    void update(Donor d) throws SQLException;
    void delete(long id) throws SQLException;
}

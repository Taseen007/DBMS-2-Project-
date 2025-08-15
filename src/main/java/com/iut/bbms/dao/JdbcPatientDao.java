package com.iut.bbms.dao;

import com.iut.bbms.config.DataSourceFactory;
import com.iut.bbms.model.BloodType;
import com.iut.bbms.model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcPatientDao implements PatientDao {
    @Override
    public long create(Patient p) throws SQLException {
        String sql = "INSERT INTO patient (patient_id, first_name, last_name, blood_type, phone, email) " +
                     "VALUES (patient_seq.NEXTVAL, ?, ?, ?, ?, ?)";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"patient_id"})) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, mapBloodType(p.getBloodType()));
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert patient");
    }
    @Override
    public Patient findById(long id) throws SQLException {
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT patient_id, first_name, last_name, blood_type, phone, email FROM patient WHERE patient_id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }
    @Override
    public List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT patient_id, first_name, last_name, blood_type, phone, email FROM patient");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }
    @Override
    public void update(Patient p) throws SQLException {
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE patient SET first_name=?, last_name=?, blood_type=?, phone=?, email=? WHERE patient_id=?")) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, mapBloodType(p.getBloodType()));
            ps.setString(4, p.getPhone());
            ps.setString(5, p.getEmail());
            ps.setLong(6, p.getPatientId());
            ps.executeUpdate();
        }
    }
    @Override
    public void delete(long id) throws SQLException {
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM patient WHERE patient_id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setPatientId(rs.getLong("patient_id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        p.setBloodType(parseBloodType(rs.getString("blood_type")));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        return p;
    }
    private String mapBloodType(com.iut.bbms.model.BloodType t) {
        if (t == null) return null;
        switch (t) {
            case A_POS: return "A+";
            case A_NEG: return "A-";
            case B_POS: return "B+";
            case B_NEG: return "B-";
            case AB_POS: return "AB+";
            case AB_NEG: return "AB-";
            case O_POS: return "O+";
            case O_NEG: return "O-";
            default: return null;
        }
    }
    private BloodType parseBloodType(String s) {
        switch (s) {
            case "A+": return BloodType.A_POS;
            case "A-": return BloodType.A_NEG;
            case "B+": return BloodType.B_POS;
            case "B-": return BloodType.B_NEG;
            case "AB+": return BloodType.AB_POS;
            case "AB-": return BloodType.AB_NEG;
            case "O+": return BloodType.O_POS;
            case "O-": return BloodType.O_NEG;
            default: return null;
        }
    }
}

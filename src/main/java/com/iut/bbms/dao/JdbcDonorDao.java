package com.iut.bbms.dao;

import com.iut.bbms.config.DataSourceFactory;
import com.iut.bbms.model.BloodType;
import com.iut.bbms.model.Donor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcDonorDao implements DonorDao {
    @Override
    public long create(Donor d) throws SQLException {
        String sql = "INSERT INTO donor (donor_id, first_name, last_name, blood_type, phone, email, date_of_birth, gender, last_donation, eligibility) " +
                     "VALUES (donor_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"donor_id"})) {
            ps.setString(1, d.getFirstName());
            ps.setString(2, d.getLastName());
            ps.setString(3, mapBloodType(d.getBloodType()));
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setDate(6, d.getDateOfBirth()==null? null : Date.valueOf(d.getDateOfBirth()));
            ps.setString(7, d.getGender());
            ps.setDate(8, d.getLastDonation()==null? null : Date.valueOf(d.getLastDonation()));
            ps.setString(9, d.isEligible() ? "Y" : "N");
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert donor");
    }

    @Override
    public Donor findById(long id) throws SQLException {
        String sql = "SELECT donor_id, first_name, last_name, blood_type, phone, email, date_of_birth, gender, last_donation, eligibility FROM donor WHERE donor_id = ?";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    @Override
    public List<Donor> findAll() throws SQLException {
        String sql = "SELECT donor_id, first_name, last_name, blood_type, phone, email, date_of_birth, gender, last_donation, eligibility FROM donor";
        List<Donor> list = new ArrayList<>();
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public void update(Donor d) throws SQLException {
        String sql = "UPDATE donor SET first_name=?, last_name=?, blood_type=?, phone=?, email=?, date_of_birth=?, gender=?, last_donation=?, eligibility=? WHERE donor_id=?";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getFirstName());
            ps.setString(2, d.getLastName());
            ps.setString(3, mapBloodType(d.getBloodType()));
            ps.setString(4, d.getPhone());
            ps.setString(5, d.getEmail());
            ps.setDate(6, d.getDateOfBirth()==null? null : Date.valueOf(d.getDateOfBirth()));
            ps.setString(7, d.getGender());
            ps.setDate(8, d.getLastDonation()==null? null : Date.valueOf(d.getLastDonation()));
            ps.setString(9, d.isEligible() ? "Y" : "N");
            ps.setLong(10, d.getDonorId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM donor WHERE donor_id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Donor map(ResultSet rs) throws SQLException {
        Donor d = new Donor();
        d.setDonorId(rs.getLong("donor_id"));
        d.setFirstName(rs.getString("first_name"));
        d.setLastName(rs.getString("last_name"));
        d.setBloodType(parseBloodType(rs.getString("blood_type")));
        d.setPhone(rs.getString("phone"));
        d.setEmail(rs.getString("email"));
        Date dob = rs.getDate("date_of_birth");
        d.setDateOfBirth(dob==null? null : dob.toLocalDate());
        d.setGender(rs.getString("gender"));
        Date ld = rs.getDate("last_donation");
        d.setLastDonation(ld==null? null : ld.toLocalDate());
        d.setEligible("Y".equalsIgnoreCase(rs.getString("eligibility")));
        return d;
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
    private String mapBloodType(BloodType t) {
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
}

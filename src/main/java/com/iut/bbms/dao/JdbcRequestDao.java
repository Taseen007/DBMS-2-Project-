package com.iut.bbms.dao;

import com.iut.bbms.config.DataSourceFactory;
import com.iut.bbms.model.BloodRequest;
import com.iut.bbms.model.BloodType;
import com.iut.bbms.model.RequestStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcRequestDao implements RequestDao {
    @Override
    public long create(BloodRequest r) throws SQLException {
        String sql = "INSERT INTO blood_request (request_id, patient_id, blood_type, units_needed, request_date, status) " +
                     "VALUES (request_seq.NEXTVAL, ?, ?, ?, SYSDATE, ?)";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"request_id"})) {
            ps.setLong(1, r.getPatientId());
            ps.setString(2, mapBloodType(r.getBloodType()));
            ps.setInt(3, r.getUnitsNeeded());
            ps.setString(4, r.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert request");
    }

    @Override
    public BloodRequest findById(long id) throws SQLException {
        String sql = "SELECT request_id, patient_id, blood_type, units_needed, request_date, status FROM blood_request WHERE request_id=?";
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
    public List<BloodRequest> findByStatus(RequestStatus status) throws SQLException {
        String sql = "SELECT request_id, patient_id, blood_type, units_needed, request_date, status FROM blood_request WHERE status=?";
        List<BloodRequest> list = new ArrayList<>();
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public void updateStatus(long requestId, RequestStatus status) throws SQLException {
        String sql = "UPDATE blood_request SET status=? WHERE request_id=?";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, requestId);
            ps.executeUpdate();
        }
    }

    private BloodRequest map(ResultSet rs) throws SQLException {
        BloodRequest r = new BloodRequest();
        r.setRequestId(rs.getLong("request_id"));
        r.setPatientId(rs.getLong("patient_id"));
        r.setBloodType(parseBloodType(rs.getString("blood_type")));
        r.setUnitsNeeded(rs.getInt("units_needed"));
        Date rd = rs.getDate("request_date");
        r.setRequestDate(rd==null? null : rd.toLocalDate());
        r.setStatus(RequestStatus.valueOf(rs.getString("status")));
        return r;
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

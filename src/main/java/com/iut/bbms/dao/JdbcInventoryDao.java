package com.iut.bbms.dao;

import com.iut.bbms.config.DataSourceFactory;
import com.iut.bbms.model.BloodInventory;
import com.iut.bbms.model.BloodType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcInventoryDao implements InventoryDao {
    @Override
    public long create(BloodInventory inv) throws SQLException {
        String sql = "INSERT INTO blood_inventory (inventory_id, bank_id, blood_type, units_available, collection_date, expiry_date, status) " +
                     "VALUES (inventory_seq.NEXTVAL, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, new String[] {"inventory_id"})) {
            ps.setLong(1, inv.getBankId());
            ps.setString(2, mapBloodType(inv.getBloodType()));
            ps.setInt(3, inv.getUnitsAvailable());
            ps.setDate(4, inv.getCollectionDate()==null? null : Date.valueOf(inv.getCollectionDate()));
            ps.setDate(5, inv.getExpiryDate()==null? null : Date.valueOf(inv.getExpiryDate()));
            ps.setString(6, inv.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert inventory");
    }

    @Override
    public BloodInventory findById(long id) throws SQLException {
        String sql = "SELECT inventory_id, bank_id, blood_type, units_available, collection_date, expiry_date, status FROM blood_inventory WHERE inventory_id=?";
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
    public List<BloodInventory> findByType(BloodType type) throws SQLException {
        String sql = "SELECT inventory_id, bank_id, blood_type, units_available, collection_date, expiry_date, status FROM blood_inventory WHERE blood_type=?";
        List<BloodInventory> list = new ArrayList<>();
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mapBloodType(type));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public List<BloodInventory> expiringInDays(int days) throws SQLException {
        String sql = "SELECT inventory_id, bank_id, blood_type, units_available, collection_date, expiry_date, status " +
                     "FROM blood_inventory WHERE expiry_date <= (SYSDATE + ?)";
        List<BloodInventory> list = new ArrayList<>();
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public void updateUnits(long inventoryId, int delta) throws SQLException {
        String sql = "UPDATE blood_inventory SET units_available = units_available + ? WHERE inventory_id=?";
        try (Connection c = DataSourceFactory.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setLong(2, inventoryId);
            ps.executeUpdate();
        }
    }

    private BloodInventory map(ResultSet rs) throws SQLException {
        BloodInventory i = new BloodInventory();
        i.setInventoryId(rs.getLong("inventory_id"));
        i.setBankId(rs.getLong("bank_id"));
        i.setBloodType(parseBloodType(rs.getString("blood_type")));
        i.setUnitsAvailable(rs.getInt("units_available"));
        Date cd = rs.getDate("collection_date");
        i.setCollectionDate(cd==null? null : cd.toLocalDate());
        Date ed = rs.getDate("expiry_date");
        i.setExpiryDate(ed==null? null : ed.toLocalDate());
        i.setStatus(rs.getString("status"));
        return i;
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

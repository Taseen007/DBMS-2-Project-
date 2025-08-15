package com.iut.bbms.dao;

import com.iut.bbms.model.BloodInventory;
import com.iut.bbms.model.BloodType;
import java.sql.SQLException;
import java.util.List;

public interface InventoryDao {
    long create(BloodInventory inv) throws SQLException;
    BloodInventory findById(long id) throws SQLException;
    List<BloodInventory> findByType(BloodType type) throws SQLException;
    List<BloodInventory> expiringInDays(int days) throws SQLException;
    void updateUnits(long inventoryId, int delta) throws SQLException;
}

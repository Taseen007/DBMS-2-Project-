package com.iut.bbms.model;

import java.time.LocalDate;

public class BloodInventory {
    private long inventoryId;
    private long bankId;
    private BloodType bloodType;
    private int unitsAvailable;
    private LocalDate collectionDate;
    private LocalDate expiryDate;
    private String status;

    public long getInventoryId() { return inventoryId; }
    public void setInventoryId(long inventoryId) { this.inventoryId = inventoryId; }
    public long getBankId() { return bankId; }
    public void setBankId(long bankId) { this.bankId = bankId; }
    public BloodType getBloodType() { return bloodType; }
    public void setBloodType(BloodType bloodType) { this.bloodType = bloodType; }
    public int getUnitsAvailable() { return unitsAvailable; }
    public void setUnitsAvailable(int unitsAvailable) { this.unitsAvailable = unitsAvailable; }
    public LocalDate getCollectionDate() { return collectionDate; }
    public void setCollectionDate(LocalDate collectionDate) { this.collectionDate = collectionDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

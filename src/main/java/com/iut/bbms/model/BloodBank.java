package com.iut.bbms.model;

public class BloodBank {
    private long bankId;
    private String bankName;
    private String address;
    private String phone;
    private String email;

    public long getBankId() { return bankId; }
    public void setBankId(long bankId) { this.bankId = bankId; }
    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

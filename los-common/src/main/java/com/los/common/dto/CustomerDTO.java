package com.los.common.dto;

import java.io.Serializable;
import java.sql.Date;

/**
 * Plain data carrier for Customer entity.
 * Passed between Servlet -> EJB -> DAO layers.
 */
public class CustomerDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int customerId;
    private String name;
    private Date dob;
    private String address;
    private String phone;
    private String email;
    private String kycDocPath;
    private double annualIncome;
    private int creditScore;

    public CustomerDTO() {
    }

    public CustomerDTO(int customerId, String name, Date dob, String address,
                        String phone, String email, double annualIncome, int creditScore) {
        this.customerId = customerId;
        this.name = name;
        this.dob = dob;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.annualIncome = annualIncome;
        this.creditScore = creditScore;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKycDocPath() {
        return kycDocPath;
    }

    public void setKycDocPath(String kycDocPath) {
        this.kycDocPath = kycDocPath;
    }

    public double getAnnualIncome() {
        return annualIncome;
    }

    public void setAnnualIncome(double annualIncome) {
        this.annualIncome = annualIncome;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public void setCreditScore(int creditScore) {
        this.creditScore = creditScore;
    }
}

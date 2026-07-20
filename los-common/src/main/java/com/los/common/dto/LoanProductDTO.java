package com.los.common.dto;

import java.io.Serializable;

public class LoanProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productId;
    private String name;
    private double interestRate;
    private double maxAmount;
    private int maxTenureMonths;
    private String description;

    public LoanProductDTO() {
    }

    public LoanProductDTO(int productId, String name, double interestRate,
                           double maxAmount, int maxTenureMonths, String description) {
        this.productId = productId;
        this.name = name;
        this.interestRate = interestRate;
        this.maxAmount = maxAmount;
        this.maxTenureMonths = maxTenureMonths;
        this.description = description;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    public double getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(double maxAmount) {
        this.maxAmount = maxAmount;
    }

    public int getMaxTenureMonths() {
        return maxTenureMonths;
    }

    public void setMaxTenureMonths(int maxTenureMonths) {
        this.maxTenureMonths = maxTenureMonths;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

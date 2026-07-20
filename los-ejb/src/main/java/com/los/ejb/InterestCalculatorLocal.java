package com.los.ejb;

import javax.ejb.Local;

@Local
public interface InterestCalculatorLocal {

    /**
     * Standard reducing-balance EMI formula:
     *   EMI = [P x R x (1+R)^N] / [(1+R)^N - 1]
     * where R is the MONTHLY interest rate (annualRate / 12 / 100).
     */
    double calculateEMI(double principal, double annualInterestRatePercent, int tenureMonths);

    /** Total interest payable over the full tenure. */
    double calculateTotalInterest(double principal, double annualInterestRatePercent, int tenureMonths);
}

package com.los.ejb;

import javax.ejb.Stateless;

/**
 * Stateless Session Bean — pure calculation logic, no side effects, no state
 * kept between calls. This is the textbook use case for @Stateless: the
 * container can pool and reuse instances freely across concurrent requests.
 *
 * Deployment note:
 *   - JBoss / WebLogic: deployed as a real managed EJB (los-ejb.jar / inside EAR).
 *   - Tomcat (no EJB container): this class still works as a plain POJO —
 *     instantiate it directly with `new InterestCalculatorBean()` from the
 *     servlet instead of using @EJB injection, since Tomcat ignores EJB annotations.
 */
@Stateless
public class InterestCalculatorBean implements InterestCalculatorLocal {

    @Override
    public double calculateEMI(double principal, double annualInterestRatePercent, int tenureMonths) {
        if (principal <= 0 || tenureMonths <= 0) {
            throw new IllegalArgumentException("Principal and tenure must be positive");
        }
        if (annualInterestRatePercent == 0) {
            return principal / tenureMonths;
        }

        double monthlyRate = annualInterestRatePercent / 12 / 100;
        double factor = Math.pow(1 + monthlyRate, tenureMonths);
        double emi = (principal * monthlyRate * factor) / (factor - 1);

        return round(emi);
    }

    @Override
    public double calculateTotalInterest(double principal, double annualInterestRatePercent, int tenureMonths) {
        double emi = calculateEMI(principal, annualInterestRatePercent, tenureMonths);
        double totalPayment = emi * tenureMonths;
        return round(totalPayment - principal);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}

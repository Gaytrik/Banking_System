package com.los.ejb;

import com.los.common.dto.CustomerDTO;
import com.los.common.dto.LoanProductDTO;

import javax.ejb.Stateless;

/**
 * Encapsulates the loan eligibility rules. Keeping this logic OUT of the
 * servlet/DAO layers is the whole point of the EJB business tier — rules
 * can change (e.g. minimum credit score) without touching web or data code.
 */
@Stateless
public class LoanEligibilityBean implements LoanEligibilityLocal {

    private static final int MIN_CREDIT_SCORE = 650;
    private static final double MAX_INCOME_MULTIPLE = 10.0; // max loan = 10x annual income
    private static final double MIN_ANNUAL_INCOME = 200000;

    @Override
    public EligibilityResult checkEligibility(CustomerDTO customer, LoanProductDTO product, double requestedAmount) {

        if (customer.getCreditScore() < MIN_CREDIT_SCORE) {
            return new EligibilityResult(false, 0,
                    "Credit score " + customer.getCreditScore() + " is below the minimum requirement of " + MIN_CREDIT_SCORE);
        }

        if (customer.getAnnualIncome() < MIN_ANNUAL_INCOME) {
            return new EligibilityResult(false, 0,
                    "Annual income below minimum requirement of " + MIN_ANNUAL_INCOME);
        }

        double incomeBasedLimit = customer.getAnnualIncome() * MAX_INCOME_MULTIPLE;
        double maxEligible = Math.min(incomeBasedLimit, product.getMaxAmount());

        if (requestedAmount > maxEligible) {
            return new EligibilityResult(false, maxEligible,
                    String.format("Requested amount exceeds eligible limit of %.2f", maxEligible));
        }

        if (requestedAmount <= 0) {
            return new EligibilityResult(false, maxEligible, "Requested amount must be greater than zero");
        }

        return new EligibilityResult(true, maxEligible, "Eligible");
    }
}

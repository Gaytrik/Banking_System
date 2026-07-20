package com.los.ejb;

import com.los.common.dto.CustomerDTO;
import com.los.common.dto.LoanProductDTO;

@javax.ejb.Local
public interface LoanEligibilityLocal {

    /**
     * Result of an eligibility check: whether the applicant qualifies,
     * plus the maximum amount they're eligible for and a human-readable reason.
     */
    class EligibilityResult {
        public final boolean eligible;
        public final double maxEligibleAmount;
        public final String reason;

        public EligibilityResult(boolean eligible, double maxEligibleAmount, String reason) {
            this.eligible = eligible;
            this.maxEligibleAmount = maxEligibleAmount;
            this.reason = reason;
        }
    }

    EligibilityResult checkEligibility(CustomerDTO customer, LoanProductDTO product, double requestedAmount);
}

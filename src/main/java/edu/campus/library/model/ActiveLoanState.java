package edu.campus.library.model;

import java.time.LocalDate;

public final class ActiveLoanState implements LoanState {
    @Override
    public String getName() {
        return "ACTIVE";
    }

    @Override
    public void returnLoan(Loan loan, LocalDate returnDate) {
        loan.transitionToReturned(returnDate);
    }

    @Override
    public boolean isActive() {
        return true;
    }
}

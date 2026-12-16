package edu.campus.library.model;

import java.time.LocalDate;

public final class ReturnedLoanState implements LoanState {
    @Override
    public String getName() {
        return "RETURNED";
    }

    @Override
    public void returnLoan(Loan loan, LocalDate returnDate) {
        throw new IllegalStateException("Loan " + loan.getId() + " has already been returned.");
    }

    @Override
    public boolean isActive() {
        return false;
    }
}

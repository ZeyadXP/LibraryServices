package edu.campus.library.model;

import java.time.LocalDate;

public interface LoanState {
    String getName();

    void returnLoan(Loan loan, LocalDate returnDate);

    boolean isActive();
}

package edu.campus.library.policy;

public interface BorrowingPolicy {
    String getName();

    int getLoanPeriodDays();

    int getMaximumActiveLoans();
}

package edu.campus.library.policy;

public final class StudentBorrowingPolicy implements BorrowingPolicy {
    @Override
    public String getName() {
        return "Student";
    }

    @Override
    public int getLoanPeriodDays() {
        return 14;
    }

    @Override
    public int getMaximumActiveLoans() {
        return 3;
    }
}

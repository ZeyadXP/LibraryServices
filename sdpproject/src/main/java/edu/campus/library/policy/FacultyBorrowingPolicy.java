package edu.campus.library.policy;

public final class FacultyBorrowingPolicy implements BorrowingPolicy {
    @Override
    public String getName() {
        return "Faculty";
    }

    @Override
    public int getLoanPeriodDays() {
        return 28;
    }

    @Override
    public int getMaximumActiveLoans() {
        return 5;
    }
}

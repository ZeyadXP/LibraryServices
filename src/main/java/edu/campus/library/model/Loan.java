package edu.campus.library.model;

import java.time.LocalDate;
import java.util.Objects;

public final class Loan {
    private final String id;
    private final String memberId;
    private final String itemId;
    private final LocalDate borrowedOn;
    private final LocalDate dueDate;
    private LoanState state = new ActiveLoanState();
    private LocalDate returnedOn;

    public Loan(
            String id, String memberId, String itemId, LocalDate borrowedOn, LocalDate dueDate) {
        this.id = requireText(id, "Loan ID");
        this.memberId = requireText(memberId, "Member ID");
        this.itemId = requireText(itemId, "Item ID");
        this.borrowedOn = Objects.requireNonNull(borrowedOn, "Borrow date is required");
        this.dueDate = Objects.requireNonNull(dueDate, "Due date is required");
        if (dueDate.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Due date cannot be before the borrow date.");
        }
    }

    public String getId() {
        return id;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getItemId() {
        return itemId;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LoanState getState() {
        return state;
    }

    public LocalDate getReturnedOn() {
        return returnedOn;
    }

    public boolean isActive() {
        return state.isActive();
    }

    public void returnOn(LocalDate returnDate) {
        Objects.requireNonNull(returnDate, "Return date is required");
        state.returnLoan(this, returnDate);
    }

    void transitionToReturned(LocalDate returnDate) {
        returnedOn = returnDate;
        state = new ReturnedLoanState();
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "%s | member %s | item %s | due %s | %s".formatted(
                id, memberId, itemId, dueDate, state.getName());
    }
}

package edu.campus.library.model;

import edu.campus.library.policy.BorrowingPolicy;
import java.util.Objects;

public final class Member {
    private final String id;
    private final String name;
    private final BorrowingPolicy borrowingPolicy;

    public Member(String id, String name, BorrowingPolicy borrowingPolicy) {
        this.id = requireText(id, "Member ID");
        this.name = requireText(name, "Member name");
        this.borrowingPolicy = Objects.requireNonNull(
                borrowingPolicy, "Borrowing policy is required");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BorrowingPolicy getBorrowingPolicy() {
        return borrowingPolicy;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "%s | %s | %s".formatted(id, name, borrowingPolicy.getName());
    }
}

package edu.campus.library.model;

import java.util.Objects;

public final class Reservation {
    public enum Status {
        ACTIVE,
        READY_FOR_PICKUP,
        FULFILLED,   // for the member that borrowed the held item
        CANCELLED
    }

    private final String id;
    private final String memberId;
    private final String itemId;
    private Status status = Status.ACTIVE;

    public Reservation(String id, String memberId, String itemId) {
        this.id = requireText(id, "Reservation ID");
        this.memberId = requireText(memberId, "Member ID");
        this.itemId = requireText(itemId, "Item ID");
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

    public Status getStatus() {
        return status;
    }

    

    public boolean isOpen() {
        return status == Status.ACTIVE || status == Status.READY_FOR_PICKUP;
    }

    public void markReadyForPickup() {
        requireStatus(Status.ACTIVE);
        status = Status.READY_FOR_PICKUP;
    }

    // the reserved member picked the item up = closes the reservation.
    public void markFulfilled() {
        requireStatus(Status.READY_FOR_PICKUP);
        status = Status.FULFILLED;
    }

    public void cancel() {
        if (!isOpen()) {
            throw new IllegalStateException("Reservation " + id + " is already cancelled.");
        }
        status = Status.CANCELLED;
    }

    private void requireStatus(Status expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Reservation " + id + " must be " + expected + " but is " + status + ".");
        }
    }

    private static String requireText(String value, String label) {
        Objects.requireNonNull(value, label + " is required");
        if (value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "%s | member %s | item %s | %s".formatted(id, memberId, itemId, status);
    }
}

package edu.campus.library.model;

import java.util.Objects;

public final class LibraryItem {
    private final String id;
    private final String title;
    private final ItemType type;
    private ItemStatus status;

    public LibraryItem(String id, String title, ItemType type) {
        this.id = requireText(id, "Item ID");
        this.title = requireText(title, "Title");
        this.type = Objects.requireNonNull(type, "Item type is required");
        this.status = ItemStatus.AVAILABLE;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public ItemType getType() {
        return type;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == ItemStatus.AVAILABLE;
    }

    public void markOnLoan() {
        requireStatus(ItemStatus.AVAILABLE);
        status = ItemStatus.ON_LOAN;
    }

    public void markOnHold() {
        requireStatus(ItemStatus.ON_LOAN);
        status = ItemStatus.ON_HOLD;
    }

    public void markAvailable() {
        if (status == ItemStatus.AVAILABLE) {
            throw new IllegalStateException("Item " + id + " is already available.");
        }
        status = ItemStatus.AVAILABLE;
    }

    private void requireStatus(ItemStatus expected) {
        if (status != expected) {
            throw new IllegalStateException(
                    "Item " + id + " must be " + expected + " but is " + status + ".");
        }
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "%s | %s | %s | %s".formatted(id, title, type, status);
    }
}

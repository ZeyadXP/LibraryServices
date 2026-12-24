package edu.campus.library.model;

import java.util.Objects;

// LibraryItem is now the State pattern's Context that contains state.action()
public final class LibraryItem {
    private final String id;
    private final String title;
    private final ItemType type;
    private ItemState state = new AvailableItemState();   
    private String heldForMemberId;                        // who an ON_HOLD item is waiting for

    public LibraryItem(String id, String title, ItemType type) {
        this.id = requireText(id, "Item ID");
        this.title = requireText(title, "Title");
        this.type = Objects.requireNonNull(type, "Item type is required");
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
        return state.getStatus();
    }

    public boolean isAvailable() {
        return getStatus() == ItemStatus.AVAILABLE;
    }

    public String getHeldForMemberId() {
        return heldForMemberId;
    }

    
    public void borrow(String memberId) {
        state.borrow(this, memberId);
    }

    public void giveBack(String waitingMemberId) {
        state.giveBack(this, waitingMemberId);
    }

    public void requireReservable() {
        state.requireReservable(this);
    }

    public void releaseHold(String nextMemberId) {
        state.releaseHold(this, nextMemberId);
    }

    //only the state classes may change the state. 
    void transitionTo(ItemState next, String heldFor) {
        this.state = next;
        this.heldForMemberId = heldFor;
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank.");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return "%s | %s | %s | %s".formatted(id, title, type, getStatus());
    }
}

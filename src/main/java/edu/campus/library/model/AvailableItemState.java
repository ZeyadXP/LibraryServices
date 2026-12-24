package edu.campus.library.model;


final class AvailableItemState implements ItemState {
    @Override
    public ItemStatus getStatus() {
        return ItemStatus.AVAILABLE;
    }

    @Override
    public void borrow(LibraryItem item, String memberId) {
        item.transitionTo(new OnLoanItemState(), null);
    }

    @Override
    public void giveBack(LibraryItem item, String waitingMemberId) {
        throw new IllegalStateException("Item " + item.getId() + " is not on loan.");
    }

    @Override
    public void requireReservable(LibraryItem item) {
        throw new IllegalStateException(
                "Item " + item.getId() + " is available; borrow it instead of reserving it.");
    }

    @Override
    public void releaseHold(LibraryItem item, String nextMemberId) {
        throw new IllegalStateException("Item " + item.getId() + " is not on hold.");
    }
}

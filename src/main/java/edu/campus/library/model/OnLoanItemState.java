package edu.campus.library.model;


final class OnLoanItemState implements ItemState {
    @Override
    public ItemStatus getStatus() {
        return ItemStatus.ON_LOAN;
    }

    @Override
    public void borrow(LibraryItem item, String memberId) {
        
        throw new IllegalStateException(
                "Item " + item.getId() + " is ON_LOAN and cannot be borrowed.");
    }

    @Override
    public void giveBack(LibraryItem item, String waitingMemberId) {
        if (waitingMemberId == null) {
            item.transitionTo(new AvailableItemState(), null);
        } else {
            item.transitionTo(new OnHoldItemState(), waitingMemberId);
        }
    }

    @Override
    public void requireReservable(LibraryItem item) {
        // reservable = nothing to check
    }

    @Override
    public void releaseHold(LibraryItem item, String nextMemberId) {
        throw new IllegalStateException("Item " + item.getId() + " is not on hold.");
    }
}

package edu.campus.library.model;

/*
 only the first memebr in the waiting queue can now pick up the item he reserved
 */
final class OnHoldItemState implements ItemState {
    @Override
    public ItemStatus getStatus() {
        return ItemStatus.ON_HOLD;
    }

    @Override
    public void borrow(LibraryItem item, String memberId) {
        if (!memberId.equals(item.getHeldForMemberId())) {
            throw new IllegalStateException(
                    "Item " + item.getId() + " is ON_HOLD for another member and cannot be borrowed.");
        }
        item.transitionTo(new OnLoanItemState(), null);
    }

    @Override
    public void giveBack(LibraryItem item, String waitingMemberId) {
        throw new IllegalStateException("Item " + item.getId() + " is not on loan.");
    }

    @Override
    public void requireReservable(LibraryItem item) {
        // reservable = nothing to check
    }

    @Override
    public void releaseHold(LibraryItem item, String nextMemberId) {
        if (nextMemberId == null) {
            item.transitionTo(new AvailableItemState(), null);
        } else {
            item.transitionTo(new OnHoldItemState(), nextMemberId); //  hold passes down the queue
        }
    }
}

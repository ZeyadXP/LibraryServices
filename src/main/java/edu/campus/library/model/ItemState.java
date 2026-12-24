package edu.campus.library.model;

//Moved the state life cycle from library services to the state pattern section
 
public interface ItemState {
    
    ItemStatus getStatus();

    
    void borrow(LibraryItem item, String memberId);

    /**
     * The item is returned. If someone is waiting (waitingMemberId != null) the item goes
     * on hold for them, otherwise it becomes available.
     */
    void giveBack(LibraryItem item, String waitingMemberId);

    
    void requireReservable(LibraryItem item);

    //when cancelling the reservation
    void releaseHold(LibraryItem item, String nextMemberId);
}

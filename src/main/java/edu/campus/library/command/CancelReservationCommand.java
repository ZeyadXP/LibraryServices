package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record CancelReservationCommand(String memberId, String itemId)
        implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var reservation = library.cancelReservation(memberId, itemId);
        return "Reservation %s cancelled.".formatted(reservation.getId());
    }

    // undoing a cancel = reserving again (the member goes to the end of the queue,
    // and it is refused if the item has meanwhile become available).
    @Override
    public String undo(LibraryService library) {
        var reservation = library.requestReservation(memberId, itemId);
        return "Reservation %s created (undo of cancel).".formatted(reservation.getId());
    }

    @Override
    public String describe() {
        return "CancelReservation(%s, %s)".formatted(memberId, itemId);
    }
}

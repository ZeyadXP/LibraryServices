package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record CancelReservationCommand(String memberId, String itemId)
        implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var reservation = library.cancelReservation(memberId, itemId);
        return "Reservation %s cancelled.".formatted(reservation.getId());
    }
}

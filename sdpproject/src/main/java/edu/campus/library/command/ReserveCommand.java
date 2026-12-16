package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record ReserveCommand(String memberId, String itemId) implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var reservation = library.requestReservation(memberId, itemId);
        return "Reservation %s created (%s)."
                .formatted(reservation.getId(), reservation.getStatus());
    }
}

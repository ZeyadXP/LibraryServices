package edu.campus.library.service;

import edu.campus.library.model.Reservation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ReservationRegistry {
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int nextId = 1;

    Reservation create(String memberId, String itemId) {
        Reservation reservation = new Reservation(
                "R-%03d".formatted(nextId++), memberId, itemId);
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    Reservation findOpenForItem(String itemId) {
        return reservations.values().stream()
                .filter(Reservation::isOpen)
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    Reservation requireOpenForMember(String memberId, String itemId) {
        return reservations.values().stream()
                .filter(Reservation::isOpen)
                .filter(reservation -> reservation.getMemberId().equals(memberId))
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new LibraryOperationException(
                        "No open reservation exists for member %s and item %s."
                                .formatted(memberId, itemId)));
    }

    List<Reservation> all() {
        return List.copyOf(reservations.values());
    }
}

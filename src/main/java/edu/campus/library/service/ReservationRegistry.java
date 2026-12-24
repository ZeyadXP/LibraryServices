package edu.campus.library.service;

import edu.campus.library.model.Reservation;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class ReservationRegistry {
    // LinkedHashMap keeps insertion order to make it fifo
    private final Map<String, Reservation> reservations = new LinkedHashMap<>();
    private int nextId = 1;

    Reservation create(String memberId, String itemId) {
        Reservation reservation = new Reservation(
                "R-%03d".formatted(nextId++), memberId, itemId);
        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    // several members can now queue and we give the item to the first one that reserved this item
    Reservation findNextWaiting(String itemId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .filter(reservation -> reservation.getStatus() == Reservation.Status.ACTIVE)
                .findFirst()
                .orElse(null);
    }

    // checks if this memebr has ready to pick reservations 
    Reservation findReadyForMember(String memberId, String itemId) {
        return reservations.values().stream()
                .filter(reservation -> reservation.getStatus() == Reservation.Status.READY_FOR_PICKUP)
                .filter(reservation -> reservation.getMemberId().equals(memberId))
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    // used to reject a duplicate reservation by the same member
    Reservation findOpenForMember(String memberId, String itemId) {
        return reservations.values().stream()
                .filter(Reservation::isOpen)
                .filter(reservation -> reservation.getMemberId().equals(memberId))
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    // queue position reported in the notification.
    long countOpenForItem(String itemId) {
        return reservations.values().stream()
                .filter(Reservation::isOpen)
                .filter(reservation -> reservation.getItemId().equals(itemId))
                .count();
    }

    Reservation requireOpenForMember(String memberId, String itemId) {
        Reservation reservation = findOpenForMember(memberId, itemId);
        if (reservation == null) {
            throw new LibraryOperationException(
                    "No open reservation exists for member %s and item %s."
                            .formatted(memberId, itemId));
        }
        return reservation;
    }

    List<Reservation> all() {
        return List.copyOf(reservations.values());
    }
}

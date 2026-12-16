package edu.campus.library.service;

import edu.campus.library.event.LibraryEvent;
import edu.campus.library.event.LibraryEventType;
import edu.campus.library.event.LibraryObserver;
import edu.campus.library.model.ItemStatus;
import edu.campus.library.model.LibraryItem;
import edu.campus.library.model.Loan;
import edu.campus.library.model.Member;
import edu.campus.library.model.Reservation;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LibraryService {
    private final Catalog catalog = new Catalog();
    private final MemberRegistry members = new MemberRegistry();
    private final LoanRegistry loans = new LoanRegistry();
    private final ReservationRegistry reservations = new ReservationRegistry();
    private final List<LibraryObserver> observers = new ArrayList<>();
    private final Clock clock;

    public LibraryService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock is required");
    }

    public void addObserver(LibraryObserver observer) {
        observers.add(Objects.requireNonNull(observer, "Observer is required"));
    }

    public void registerMember(Member member) {
        members.register(member);
    }

    public void addItem(LibraryItem item) {
        catalog.add(item);
    }

    public List<LibraryItem> listCatalog() {
        return catalog.list();
    }

    public List<LibraryItem> searchCatalog(String query) {
        return catalog.search(query);
    }

    public List<Loan> listLoans(String memberId) {
        members.require(memberId);
        return loans.listForMember(memberId);
    }

    public List<Reservation> listReservations() {
        return reservationsSnapshot();
    }

    public Loan borrow(String memberId, String itemId) {
        Member member = members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        if (!item.isAvailable()) {
            throw new LibraryOperationException(
                    "Item %s is %s and cannot be borrowed.".formatted(itemId, item.getStatus()));
        }
        var policy = member.getBorrowingPolicy();
        long activeLoans = loans.countActiveForMember(memberId);
        if (activeLoans >= policy.getMaximumActiveLoans()) {
            throw new LibraryOperationException(
                    "%s members may have at most %d active loans."
                            .formatted(policy.getName(), policy.getMaximumActiveLoans()));
        }

        item.markOnLoan();
        LocalDate borrowedOn = LocalDate.now(clock);
        Loan loan = loans.create(
                memberId, itemId, borrowedOn, policy.getLoanPeriodDays());
        publish(new LibraryEvent(
                LibraryEventType.LOAN_CREATED,
                memberId,
                itemId,
                "Borrowed %s; due %s (%s policy, %d days).".formatted(
                        item.getTitle(),
                        loan.getDueDate(),
                        policy.getName(),
                        policy.getLoanPeriodDays())));
        return loan;
    }

    public Loan returnItem(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        Loan loan = loans.requireForReturn(memberId, itemId);
        loan.returnOn(LocalDate.now(clock));
        Reservation waitingReservation = reservations.findOpenForItem(itemId);
        if (waitingReservation == null) {
            item.markAvailable();
        } else {
            waitingReservation.markReadyForPickup();
            item.markOnHold();
        }

        publish(new LibraryEvent(
                LibraryEventType.LOAN_RETURNED,
                memberId,
                itemId,
                "Returned %s; loan %s is %s.".formatted(
                        item.getTitle(), loan.getId(), loan.getState().getName())));
        if (waitingReservation != null) {
            publish(new LibraryEvent(
                    LibraryEventType.RESERVATION_READY,
                    waitingReservation.getMemberId(),
                    itemId,
                    "%s is ready for pickup; reservation %s."
                            .formatted(item.getTitle(), waitingReservation.getId())));
        }
        return loan;
    }

    public Reservation requestReservation(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        if (item.getStatus() == ItemStatus.AVAILABLE) {
            throw new LibraryOperationException(
                    "Item %s is available; borrow it instead of reserving it.".formatted(itemId));
        }
        Reservation current = reservations.findOpenForItem(itemId);
        if (current != null) {
            throw new LibraryOperationException(
                    "Item %s already has an open reservation (%s)."
                            .formatted(itemId, current.getId()));
        }
        Reservation reservation = reservations.create(memberId, itemId);
        publish(new LibraryEvent(
                LibraryEventType.RESERVATION_CREATED,
                memberId,
                itemId,
                "Reservation %s placed for %s.".formatted(
                        reservation.getId(), item.getTitle())));
        return reservation;
    }

    public Reservation cancelReservation(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        Reservation reservation = reservations.requireOpenForMember(memberId, itemId);
        boolean wasReady = reservation.getStatus() == Reservation.Status.READY_FOR_PICKUP;
        reservation.cancel();
        if (wasReady) {
            item.markAvailable();
        }
        publish(new LibraryEvent(
                LibraryEventType.RESERVATION_CANCELLED,
                memberId,
                itemId,
                "Cancelled reservation %s for %s.".formatted(
                        reservation.getId(), item.getTitle())));
        return reservation;
    }

    private void publish(LibraryEvent event) {
        for (LibraryObserver observer : List.copyOf(observers)) {
            observer.onLibraryEvent(event);
        }
    }

    private List<Reservation> reservationsSnapshot() {
        return reservations.all();
    }
}

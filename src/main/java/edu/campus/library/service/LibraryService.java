package edu.campus.library.service;

import edu.campus.library.event.LibraryEvent;
import edu.campus.library.event.LibraryEventPublisher;
import edu.campus.library.event.LibraryEventType;
import edu.campus.library.event.LibraryObserver;
import edu.campus.library.model.LibraryItem;
import edu.campus.library.model.Loan;
import edu.campus.library.model.Member;
import edu.campus.library.model.Reservation;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// no longer the observer subject or checks the policy rules or the state transitions only a Facade
 
public final class LibraryService {
    private final Catalog catalog = new Catalog();
    private final MemberRegistry members = new MemberRegistry();
    private final LoanRegistry loans = new LoanRegistry();
    private final ReservationRegistry reservations = new ReservationRegistry();
    private final LibraryEventPublisher events = new LibraryEventPublisher(); 
    private final Clock clock;

    public LibraryService(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock is required");
    }

    public void addObserver(LibraryObserver observer) {
        events.addObserver(observer); // delegates to the publisher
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

    // Full loan history for a member 
    public List<Loan> listLoans(String memberId) {
        members.require(memberId);
        return loans.listForMember(memberId);
    }

    //only the loans the member currently has 
    public List<Loan> listActiveLoans(String memberId) {
        members.require(memberId);
        return loans.listActiveForMember(memberId);
    }

    public List<Reservation> listReservations() {
        return reservations.all();
    }

    public Loan borrow(String memberId, String itemId) {
        Member member = members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        var policy = member.getBorrowingPolicy();

        
        // policy rule checking in the strategy only
        Optional<String> violation = policy.findViolation(item, loans.countActiveForMember(memberId));
        if (violation.isPresent()) {
            throw new LibraryOperationException(violation.get());
        }

        
        // The item's state will decide the transition
        item.borrow(memberId);

        // if this member was the one the item was held for, close that reservation.
        Reservation ready = reservations.findReadyForMember(memberId, itemId);
        if (ready != null) {
            ready.markFulfilled();
        }

        LocalDate borrowedOn = LocalDate.now(clock);
        int days = policy.getLoanPeriodDays(item); 
        Loan loan = loans.create(memberId, itemId, borrowedOn, days);
        events.publish(new LibraryEvent(
                LibraryEventType.LOAN_CREATED,
                memberId,
                itemId,
                "Borrowed %s; due %s (%s policy, %d days).".formatted(
                        item.getTitle(), loan.getDueDate(), policy.getName(), days)));
        return loan;
    }

    public Loan returnItem(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        Loan loan = loans.requireForReturn(memberId, itemId);
        loan.returnOn(LocalDate.now(clock));   // Loan State: rejects a second return

        // first waiting member in the queue 
        Reservation waiting = reservations.findNextWaiting(itemId);
        item.giveBack(waiting == null ? null : waiting.getMemberId());
        if (waiting != null) {
            waiting.markReadyForPickup();
        }

        events.publish(new LibraryEvent(
                LibraryEventType.LOAN_RETURNED,
                memberId,
                itemId,
                "Returned %s; loan %s is %s.".formatted(
                        item.getTitle(), loan.getId(), loan.getState().getName())));
        if (waiting != null) {
            events.publish(new LibraryEvent(
                    LibraryEventType.RESERVATION_READY,
                    waiting.getMemberId(),
                    itemId,
                    "%s is ready for pickup; reservation %s."
                            .formatted(item.getTitle(), waiting.getId())));
        }
        return loan;
    }

    public Reservation requestReservation(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);

        item.requireReservable();

        // a member cannot reserve an item they are currently borrowing.
        if (loans.hasActiveLoan(memberId, itemId)) {
            throw new LibraryOperationException(
                    "Member %s already has item %s on loan.".formatted(memberId, itemId));
        }
        Reservation current = reservations.findOpenForMember(memberId, itemId);
        if (current != null) {
            throw new LibraryOperationException(
                    "Member %s already has an open reservation (%s) for item %s."
                            .formatted(memberId, current.getId(), itemId));
        }

        Reservation reservation = reservations.create(memberId, itemId);
        events.publish(new LibraryEvent(
                LibraryEventType.RESERVATION_CREATED,
                memberId,
                itemId,
                "Reservation %s placed for %s (queue position %d).".formatted(
                        reservation.getId(), item.getTitle(),
                        reservations.countOpenForItem(itemId))));
        return reservation;
    }

    public Reservation cancelReservation(String memberId, String itemId) {
        members.require(memberId);
        LibraryItem item = catalog.require(itemId);
        Reservation reservation = reservations.requireOpenForMember(memberId, itemId);
        boolean wasReady = reservation.getStatus() == Reservation.Status.READY_FOR_PICKUP;
        reservation.cancel();
        events.publish(new LibraryEvent(
                LibraryEventType.RESERVATION_CANCELLED,
                memberId,
                itemId,
                "Cancelled reservation %s for %s.".formatted(
                        reservation.getId(), item.getTitle())));

        if (wasReady) {
            // the hold passes to the next member in the queue instead of
            // making the item available 
            Reservation next = reservations.findNextWaiting(itemId);
            item.releaseHold(next == null ? null : next.getMemberId()); 
            if (next != null) {
                next.markReadyForPickup();
                events.publish(new LibraryEvent(
                        LibraryEventType.RESERVATION_READY,
                        next.getMemberId(),
                        itemId,
                        "%s is ready for pickup; reservation %s."
                                .formatted(item.getTitle(), next.getId())));
            }
        }
        return reservation;
    }
}

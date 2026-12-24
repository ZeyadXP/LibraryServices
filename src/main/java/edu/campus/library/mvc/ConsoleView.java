package edu.campus.library.mvc;

import edu.campus.library.event.ActivityLogObserver;
import edu.campus.library.event.MemberNoticeObserver;
import edu.campus.library.model.LibraryItem;
import edu.campus.library.model.Loan;
import edu.campus.library.model.Reservation;
import java.util.List;

public final class ConsoleView {
    public void heading(String text) {
        System.out.println("\n=== " + text + " ===");
    }

    public void message(String text) {
        System.out.println(text);
    }

    public void result(String action, String result) {
        System.out.println(action + " -> " + result);
    }

    public void error(String action, String message) {
        System.out.println(action + " -> REJECTED: " + message);
    }

    public void showItems(List<LibraryItem> items) {
        if (items.isEmpty()) {
            System.out.println("(no catalog items)");
            return;
        }
        items.forEach(item -> System.out.println(item));
    }

    public void showLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("(no loans)");
            return;
        }
        loans.forEach(loan -> System.out.println(loan));
    }

    public void showReservations(List<Reservation> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("(no reservations)");
            return;
        }
        reservations.forEach(reservation -> System.out.println(reservation));
    }

    // prints the command history kept by the invoker.
    public void showLines(List<String> lines) {
        if (lines.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        lines.forEach(line -> System.out.println("- " + line));
    }

    public void showNotices(MemberNoticeObserver observer) {
        observer.getNotices().forEach(notice -> System.out.println("- " + notice));
    }

    public void showActivityLog(ActivityLogObserver observer) {
        observer.getEntries().forEach(entry -> System.out.println("- " + entry));
    }
}

package edu.campus.library.service;

import edu.campus.library.model.Loan;
import java.util.ArrayList;
import java.util.List;

final class LoanRegistry {
    private final List<Loan> loans = new ArrayList<>();
    private int nextId = 1;

    Loan create(String memberId, String itemId, java.time.LocalDate borrowedOn, int loanDays) {
        Loan loan = new Loan(
                "L-%03d".formatted(nextId++),
                memberId,
                itemId,
                borrowedOn,
                borrowedOn.plusDays(loanDays));
        loans.add(loan);
        return loan;
    }

    long countActiveForMember(String memberId) {
        return loans.stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getMemberId().equals(memberId))
                .count();
    }

    // lets the service refuse a reservation for an item the member already holds.
    boolean hasActiveLoan(String memberId, String itemId) {
        return loans.stream()
                .filter(Loan::isActive)
                .anyMatch(loan -> loan.getMemberId().equals(memberId)
                        && loan.getItemId().equals(itemId));
    }

    List<Loan> listActiveForMember(String memberId) {
        return loans.stream()
                .filter(Loan::isActive)
                .filter(loan -> loan.getMemberId().equals(memberId))
                .toList();
    }

    Loan requireForReturn(String memberId, String itemId) {
        Loan mostRecentReturned = null;
        for (int index = loans.size() - 1; index >= 0; index--) {
            Loan loan = loans.get(index);
            if (!loan.getMemberId().equals(memberId) || !loan.getItemId().equals(itemId)) {
                continue;
            }
            if (loan.isActive()) {
                return loan;
            }
            if (mostRecentReturned == null) {
                mostRecentReturned = loan;
            }
        }
        if (mostRecentReturned != null) {
            return mostRecentReturned;
        }
        throw new LibraryOperationException(
                "No loan exists for member %s and item %s."
                        .formatted(memberId, itemId));
    }

    List<Loan> listForMember(String memberId) {
        return loans.stream()
                .filter(loan -> loan.getMemberId().equals(memberId))
                .toList();
    }
}

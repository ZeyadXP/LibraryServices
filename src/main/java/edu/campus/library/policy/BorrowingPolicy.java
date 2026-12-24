package edu.campus.library.policy;

import edu.campus.library.model.LibraryItem;
import java.util.Optional;

// the policy is now the one responisble for rule validation through findViolation
public interface BorrowingPolicy {
    String getName();

    int getLoanPeriodDays(LibraryItem item);

    int getMaximumActiveLoans();

    //empty = no violation and borrowing allowed, otherwise the reason it is refused. 
    Optional<String> findViolation(LibraryItem item, long activeLoans);
}

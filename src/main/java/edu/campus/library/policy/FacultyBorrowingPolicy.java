package edu.campus.library.policy;

import edu.campus.library.model.ItemType;
import edu.campus.library.model.LibraryItem;
import java.util.Optional;

public final class FacultyBorrowingPolicy implements BorrowingPolicy {
    @Override
    public String getName() {
        return "Faculty";
    }

    // faculty may borrow reference items, but only for a short period.
    @Override
    public int getLoanPeriodDays(LibraryItem item) {
        return item.getType() == ItemType.REFERENCE ? 3 : 28;
    }

    @Override
    public int getMaximumActiveLoans() {
        return 5;
    }

    // limit check moved here from LibraryService.
    @Override
    public Optional<String> findViolation(LibraryItem item, long activeLoans) {
        if (activeLoans >= getMaximumActiveLoans()) {
            return Optional.of("%s members may have at most %d active loans."
                    .formatted(getName(), getMaximumActiveLoans()));
        }
        return Optional.empty();
    }
}

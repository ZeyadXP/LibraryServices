package edu.campus.library.policy;

import edu.campus.library.model.ItemType;
import edu.campus.library.model.LibraryItem;
import java.util.Optional;

public final class StudentBorrowingPolicy implements BorrowingPolicy {
    @Override
    public String getName() {
        return "Student";
    }

    @Override
    public int getLoanPeriodDays(LibraryItem item) {
        return 14;
    }

    @Override
    public int getMaximumActiveLoans() {
        return 3;
    }

    // the limit check moved here from LibraryService, and students can not
    // borrow reference items to give the two policies a more visible difference.
    @Override
    public Optional<String> findViolation(LibraryItem item, long activeLoans) {
        if (item.getType() == ItemType.REFERENCE) {
            return Optional.of("Student members cannot borrow reference items.");
        }
        if (activeLoans >= getMaximumActiveLoans()) {
            return Optional.of("%s members may have at most %d active loans."
                    .formatted(getName(), getMaximumActiveLoans()));
        }
        return Optional.empty();
    }
}

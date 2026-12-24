package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record ReturnCommand(String memberId, String itemId) implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var loan = library.returnItem(memberId, itemId);
        return "Loan %s returned; state is %s."
                .formatted(loan.getId(), loan.getState().getName());
    }

    // undoing a return = borrowing again. This creates a new loan (new due date) and
    // is refused by the item's State if the item is already held for or borrowed by someone else.
    @Override
    public String undo(LibraryService library) {
        var loan = library.borrow(memberId, itemId);
        return "Loan %s created; due %s (undo of return).".formatted(loan.getId(), loan.getDueDate());
    }

    @Override
    public String describe() {
        return "Return(%s, %s)".formatted(memberId, itemId);
    }
}

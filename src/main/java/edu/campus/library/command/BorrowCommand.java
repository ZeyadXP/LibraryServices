package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record BorrowCommand(String memberId, String itemId) implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var loan = library.borrow(memberId, itemId);
        return "Loan %s created; due %s.".formatted(loan.getId(), loan.getDueDate());
    }

    // undoing a borrow = returning the item. If someone is waiting then the normal
    // return logic puts the item on hold for them.
    @Override
    public String undo(LibraryService library) {
        var loan = library.returnItem(memberId, itemId);
        return "Loan %s returned (undo of borrow).".formatted(loan.getId());
    }

    @Override
    public String describe() {
        return "Borrow(%s, %s)".formatted(memberId, itemId);
    }
}

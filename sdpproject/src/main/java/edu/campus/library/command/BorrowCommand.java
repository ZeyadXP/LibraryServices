package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record BorrowCommand(String memberId, String itemId) implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var loan = library.borrow(memberId, itemId);
        return "Loan %s created; due %s.".formatted(loan.getId(), loan.getDueDate());
    }
}

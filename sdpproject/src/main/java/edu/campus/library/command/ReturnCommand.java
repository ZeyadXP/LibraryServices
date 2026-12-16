package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public record ReturnCommand(String memberId, String itemId) implements LibraryCommand {
    @Override
    public String execute(LibraryService library) {
        var loan = library.returnItem(memberId, itemId);
        return "Loan %s returned; state is %s."
                .formatted(loan.getId(), loan.getState().getName());
    }
}

package edu.campus.library.mvc;

import edu.campus.library.command.BorrowCommand;
import edu.campus.library.command.CancelReservationCommand;
import edu.campus.library.command.LibraryCommand;
import edu.campus.library.command.ReserveCommand;
import edu.campus.library.command.ReturnCommand;
import edu.campus.library.event.ActivityLogObserver;
import edu.campus.library.event.MemberNoticeObserver;
import edu.campus.library.service.LibraryOperationException;
import edu.campus.library.service.LibraryService;

public final class LibraryController {
    private final LibraryService library;
    private final ConsoleView view;
    private final MemberNoticeObserver notices;
    private final ActivityLogObserver activityLog;

    public LibraryController(
            LibraryService library,
            ConsoleView view,
            MemberNoticeObserver notices,
            ActivityLogObserver activityLog) {
        this.library = library;
        this.view = view;
        this.notices = notices;
        this.activityLog = activityLog;
    }

    public void runDemo() {
        view.heading("Campus Library Circulation");
        view.message("MVC console demo | Facade: LibraryService | Commands execute circulation requests");
        view.heading("Catalog search: \"design\"");
        view.showItems(library.searchCatalog("design"));
        view.heading("Initial catalog");
        view.showItems(library.listCatalog());

        run("Borrow B-101 as student S-001", new BorrowCommand("S-001", "B-101"));
        run("Borrow B-102 as faculty F-001", new BorrowCommand("F-001", "B-102"));
        view.message("Strategy policies: Student=14 days/max 3; Faculty=28 days/max 5.");
        run("Invalid borrow: F-001 requests unavailable B-101",
                new BorrowCommand("F-001", "B-101"));
        run("Invalid return: F-001 tries to return S-001's B-101",
                new ReturnCommand("F-001", "B-101"));
        run("Reserve unavailable B-101 for F-001", new ReserveCommand("F-001", "B-101"));
        run("Return B-101 as S-001", new ReturnCommand("S-001", "B-101"));
        run("Invalid repeat return: return B-101 again as S-001",
                new ReturnCommand("S-001", "B-101"));

        view.heading("After return: loan state and held catalog item");
        view.showLoans(library.listLoans("S-001"));
        view.showLoans(library.listLoans("F-001"));
        view.showItems(library.searchCatalog("B-101"));
        view.showReservations(library.listReservations());

        view.heading("Observer 1: member notices");
        view.showNotices(notices);
        view.heading("Observer 2: independent activity log");
        view.showActivityLog(activityLog);

        run("Cancel ready reservation for F-001", new CancelReservationCommand("F-001", "B-101"));
        view.heading("Final catalog and reservation state");
        view.showItems(library.listCatalog());
        view.showReservations(library.listReservations());
    }

    private void run(String label, LibraryCommand command) {
        try {
            view.result(label, command.execute(library));
        } catch (LibraryOperationException | IllegalStateException exception) {
            view.error(label, exception.getMessage());
        }
    }
}

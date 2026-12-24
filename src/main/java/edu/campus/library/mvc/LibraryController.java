package edu.campus.library.mvc;

import edu.campus.library.command.BorrowCommand;
import edu.campus.library.command.CancelReservationCommand;
import edu.campus.library.command.CommandInvoker;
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
    private final CommandInvoker invoker;   

    public LibraryController(
            LibraryService library,
            ConsoleView view,
            MemberNoticeObserver notices,
            ActivityLogObserver activityLog) {
        this.library = library;
        this.view = view;
        this.notices = notices;
        this.activityLog = activityLog;
        this.invoker = new CommandInvoker(library);
    }

    public void runDemo() {
        view.heading("Campus Library Circulation");
        view.message("MVC console demo | Facade: LibraryService | Commands run through a CommandInvoker");
        view.heading("Catalog search: \"design\"");
        view.showItems(library.searchCatalog("design"));
        view.heading("Initial catalog");
        view.showItems(library.listCatalog());

        view.heading("Borrowing under two policies (Strategy) and invalid borrows (Strategy / State)");
        run("Borrow B-101 as student S-001", new BorrowCommand("S-001", "B-101"));
        run("Borrow B-102 as faculty F-001", new BorrowCommand("F-001", "B-102"));
        view.message("Strategy policies: Student=14 days/max 3/no reference items; "
                + "Faculty=28 days (3 for reference)/max 5.");
        run("Invalid borrow: F-001 requests B-101 (ON_LOAN) [State rejects]",
                new BorrowCommand("F-001", "B-101"));
        run("Invalid borrow: student S-001 requests reference item R-201 [Strategy rejects]",
                new BorrowCommand("S-001", "R-201"));
        run("Borrow reference R-201 as faculty F-001 (3 days) [Strategy allows]",
                new BorrowCommand("F-001", "R-201"));
        run("Invalid return: F-001 tries to return S-001's B-101",
                new ReturnCommand("F-001", "B-101"));
        

        view.heading("Reservation queue (FIFO)");
        run("Invalid reserve: S-001 reserves B-101 which S-001 already holds",
                new ReserveCommand("S-001", "B-101"));
        run("Reserve B-101 for F-001 (queue position 1)", new ReserveCommand("F-001", "B-101"));
        run("Reserve B-101 for S-002 (queue position 2)", new ReserveCommand("S-002", "B-101"));
        run("Invalid duplicate: F-001 reserves B-101 again", new ReserveCommand("F-001", "B-101"));

        view.heading("Return -> ON_HOLD for the first in the queue (State)");
        run("Return B-101 as S-001", new ReturnCommand("S-001", "B-101"));
        run("Invalid repeat return: return B-101 again as S-001 [Loan State rejects]",
                new ReturnCommand("S-001", "B-101"));
        
        run("Invalid borrow: S-002 requests B-101 held for F-001 [State rejects]",
                new BorrowCommand("S-002", "B-101"));

        view.heading("State after the return");
        view.message("S-001 loan history (shows the RETURNED loan):");
        view.showLoans(library.listLoans("S-001"));
        view.message("S-001 current loans (FIX-4):");
        view.showLoans(library.listActiveLoans("S-001"));
        view.showItems(library.searchCatalog("B-101"));
        view.showReservations(library.listReservations());

        view.heading("Reserved member picks up the held item (FIX-1)");
        run("Borrow held B-101 as F-001", new BorrowCommand("F-001", "B-101"));
        view.showItems(library.searchCatalog("B-101"));
        view.showReservations(library.listReservations());

        view.heading("Command history and undo (Command)");
        view.showLines(invoker.getHistory());
        runUndo("Undo last command");
        view.showItems(library.searchCatalog("B-101"));
        view.showReservations(library.listReservations());
        run("Cancel ready reservation for S-002 -> nobody waiting, item becomes AVAILABLE",
                new CancelReservationCommand("S-002", "B-101"));

        view.heading("Observer 1: member notices");
        view.showNotices(notices);
        view.heading("Observer 2: independent activity log");
        view.showActivityLog(activityLog);

        view.heading("Final catalog, current loans and reservations");
        view.showItems(library.listCatalog());
        view.message("F-001 current loans:");
        view.showLoans(library.listActiveLoans("F-001"));
        view.showReservations(library.listReservations());
    }

    
    private void run(String label, LibraryCommand command) {
        try {
            view.result(label, invoker.run(command));
        } catch (LibraryOperationException | IllegalStateException exception) {
            view.error(label, exception.getMessage());
        }
    }

    private void runUndo(String label) {
        try {
            view.result(label, invoker.undoLast());
        } catch (LibraryOperationException | IllegalStateException exception) {
            view.error(label, exception.getMessage());
        }
    }
}

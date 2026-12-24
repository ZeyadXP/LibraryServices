package edu.campus.library;

import edu.campus.library.event.ActivityLogObserver;
import edu.campus.library.event.MemberNoticeObserver;
import edu.campus.library.model.ItemType;
import edu.campus.library.model.LibraryItem;
import edu.campus.library.model.Member;
import edu.campus.library.mvc.ConsoleView;
import edu.campus.library.mvc.LibraryController;
import edu.campus.library.policy.FacultyBorrowingPolicy;
import edu.campus.library.policy.StudentBorrowingPolicy;
import edu.campus.library.service.LibraryService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Clock demoClock = Clock.fixed(
                Instant.parse("2026-12-10T00:00:00Z"), ZoneOffset.UTC);
        LibraryService library = new LibraryService(demoClock);
        MemberNoticeObserver memberNotices = new MemberNoticeObserver();
        ActivityLogObserver activityLog = new ActivityLogObserver();
        library.addObserver(memberNotices);
        library.addObserver(activityLog);

        library.registerMember(new Member("S-001", "Rewan Abdo", new StudentBorrowingPolicy()));
        library.registerMember(new Member("F-001", "Dr. Zeyad Saied", new FacultyBorrowingPolicy()));
        // NEW[FIX-2]: a second student so the demo can show a two-member reservation queue.
        library.registerMember(new Member("S-002", "Nouran Awad", new StudentBorrowingPolicy()));
        library.addItem(new LibraryItem("B-101", "Practical Software Design", ItemType.BOOK));
        library.addItem(new LibraryItem("B-102", "Patterns for Campus Systems", ItemType.BOOK));
        library.addItem(new LibraryItem("R-201", "Research Reference Handbook", ItemType.REFERENCE));

        new LibraryController(library, new ConsoleView(), memberNotices, activityLog).runDemo();
    }
}

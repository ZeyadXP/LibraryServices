# Campus Library Circulation

## Team

| Name | ID |
|---|---:|
| Rewan Abdo Mohamed Ameen | 2300239 |
| Zeyad Saied Zakria | 2300248 |
| Nouran Awad Mohamed | 2301010 |
| Abdelrahman Khaled Abdallah | 2300405 |
| Ali Said Abdelhamid Khalil | 2300227 |

**Team ID:** Not supplied in the brief (the IDs below are member IDs).

**Assigned scenario:** Library services — borrowing, returning, and reserving campus library items.

**Java:** Java 17 or newer. This is a dependency-free Maven project and can also be opened directly in NetBeans as an existing Maven project.

## Run

From the project directory:

```sh
mvn clean compile
java -cp target/classes edu.campus.library.Main
```

## Reproducible demonstration

The sample clock is fixed at 2026-12-10, so loan dates and output are repeatable. Run the application once; it performs this sequence:

1. Registers students `S-001`, `S-002`, faculty `F-001`; adds books `B-101`, `B-102` and reference item `R-201`.
2. Searches the catalog for "design" and lists all items.
3. `S-001` borrows `B-101` (student policy, 14 days); `F-001` borrows `B-102` (faculty policy, 28 days).
4. Invalid borrows: `B-101` is on loan (rejected by the item **State**); a student requests reference item `R-201` (rejected by the **Strategy**). `F-001` then borrows `R-201` for 3 days (allowed by the faculty policy).
5. Invalid return by the wrong member is rejected.
6. Reservation queue: `S-001` cannot reserve the item they hold; `F-001` and `S-002` reserve `B-101` in FIFO order; a duplicate reservation is rejected.
7. `S-001` returns `B-101`: the item goes `ON_HOLD` for `F-001` (first in the queue). A second return and a borrow by `S-002` are both rejected.
8. Current loans (active only) vs. loan history are shown.
9. `F-001` borrows the held item; the reservation becomes `FULFILLED`.
10. The command history is printed and the last command is undone: the book is returned and the hold passes to `S-002`. `S-002` cancels, so the item is `AVAILABLE`.
11. Member notices and the independent activity log are displayed, followed by the final state.

## Pattern map

| Pattern | Concrete roles | Demonstration |
|---|---|---|
| MVC | `LibraryService` + domain entities (Model), `LibraryController` (Controller), `ConsoleView` (View) | Controller drives the demo and asks the view to render everything. |
| Strategy | `BorrowingPolicy`, `StudentBorrowingPolicy`, `FacultyBorrowingPolicy` | Each policy decides whether a borrow is allowed (`findViolation`) and the loan period. Students cannot borrow reference items. |
| Observer | `LibraryEventPublisher` (Subject), `LibraryObserver`, `MemberNoticeObserver`, `ActivityLogObserver` | Loan and reservation events update member notices and the audit log independently. |
| Command | `LibraryCommand`, `BorrowCommand`, `ReturnCommand`, `ReserveCommand`, `CancelReservationCommand`, `CommandInvoker` | Commands run through the invoker, successful ones are recorded, and the last one can be undone. |
| State | Item lifecycle: `LibraryItem` (context), `ItemState`, `AvailableItemState`, `OnLoanItemState`, `OnHoldItemState`. Loan lifecycle: `LoanState`, `ActiveLoanState`, `ReturnedLoanState` | Items are only borrowable when available or held for that member; a returned loan rejects a second return. |
| Facade | `LibraryService` over the four registries, policies, item states and the event publisher | One circulation API (borrow, return, reserve, cancel) that orchestrates the collaborators; rules live in the strategies and states. |

See `CHANGES.md` for what changed from the previous version and why.

## Contribution allocation

The brief provided the team roster but not individual work assignments. The following is a suggested allocation to confirm or edit to match the team's actual contributions:

- Rewan Abdo Mohamed Ameen — catalog and member domain/model.
- Zeyad Saied Zakria — borrowing policies and loan lifecycle.
- Nouran Awad Mohamed — event publication and observer components.
- Abdelrahman Khaled Abdallah — command objects and circulation facade.
- Ali Said Abdelhamid Khalil — MVC console flow, integration, and documentation.

## Design report

See [`design-report.pdf`](design-report.pdf) for the problem overview, design decisions, class-role mapping, demonstration instructions, and contribution allocation.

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

1. Registers student `S-001` and faculty member `F-001`; adds books `B-101`, `B-102`, and reference item `R-201`.
2. Searches the catalog for “design” and lists all items.
3. Borrows `B-101` under the student policy (14 days) and `B-102` under the faculty policy (28 days).
4. Attempts to borrow the already-loaned `B-101` and to return it as the wrong member; both are rejected with clear messages.
5. Reserves unavailable `B-101` for `F-001`, then returns it as `S-001`. The loan changes to `RETURNED`; the item becomes `ON_HOLD` for the reservation.
6. Attempts a second return of the returned loan; the returned loan state rejects the invalid transition.
7. Displays current loans, reservation status, member notices, and the independent activity log.
8. Cancels the ready reservation and displays the final catalog (`B-101` is available again).

## Pattern map

| Pattern | Concrete roles | Demonstration |
|---|---|---|
| MVC | `LibraryService` and domain entities (Model), `LibraryController` (Controller), `ConsoleView` (View) | Controller coordinates the demo and asks the view to render catalog, loans, outcomes, and notifications. |
| Strategy | `BorrowingPolicy`, `StudentBorrowingPolicy`, `FacultyBorrowingPolicy` | The same borrow operation applies distinct loan durations and loan limits based on the member's policy. |
| Observer | `LibraryObserver`, `MemberNoticeObserver`, `ActivityLogObserver` | Loan/reservation events independently update member notices and the audit log. |
| Command | `LibraryCommand`, `BorrowCommand`, `ReturnCommand`, `ReserveCommand`, `CancelReservationCommand` | The controller submits distinct operation objects; each command invokes the service and returns a user-facing result. |
| State | `LoanState`, `ActiveLoanState`, `ReturnedLoanState`, `Loan` | A loan transitions on return; returned loans reject a second return and no longer count against a member's active-loan limit. |
| Facade | `LibraryService` over catalog, member, loan, reservation registries and observers | Provides one circulation API that validates and coordinates multi-object borrow, return, reserve, and cancel operations. |

## Contribution allocation

The brief provided the team roster but not individual work assignments. The following is a suggested allocation to confirm or edit to match the team's actual contributions:

- Rewan Abdo Mohamed Ameen — catalog and member domain/model.
- Zeyad Saied Zakria — borrowing policies and loan lifecycle.
- Nouran Awad Mohamed — event publication and observer components.
- Abdelrahman Khaled Abdallah — command objects and circulation facade.
- Ali Said Abdelhamid Khalil — MVC console flow, integration, and documentation.

## Design report

See [`design-report.pdf`](design-report.pdf) for the problem overview, design decisions, class-role mapping, demonstration instructions, and contribution allocation.

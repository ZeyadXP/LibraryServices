# Pattern -> class mapping (fill as you code; reuse in report/UML)
| Pattern | Role | Class |
|---|---|---|
| MVC | Model | LibraryItem, Member, Loan, Reservation, Catalog, ... |
| MVC | View | LibraryView, ConsoleLibraryView |
| MVC | Controller | LibraryController |
| Strategy | Strategy / Concrete | BorrowingPolicy / StudentBorrowingPolicy, FacultyBorrowingPolicy |
| Strategy | Context | (decide: LibraryFacade or BorrowCommand) |
| Observer | Subject / Observers | LibraryEventPublisher / MemberNotifier, AuditLogger |
| Command | Command / Invoker / Receiver | Command, *Command / CommandInvoker / LibraryFacade |
| State | State / Context | ItemState, *State / LibraryItem |
| Facade | Facade | LibraryFacade |

package edu.campus.library.command;

import edu.campus.library.service.LibraryOperationException;
import edu.campus.library.service.LibraryService;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/* the Invoker calls command.execute(library) directly instead of the controller*/
public final class CommandInvoker {
    private final LibraryService library;               // the Receiver
    private final Deque<LibraryCommand> history = new ArrayDeque<>();

    public CommandInvoker(LibraryService library) {
        this.library = library;
    }

    public String run(LibraryCommand command) {
        String result = command.execute(library);       // throws on invalid operations -> not recorded
        history.push(command);
        return result;
    }

    public String undoLast() {
        LibraryCommand last = history.peek();
        if (last == null) {
            throw new LibraryOperationException("Nothing to undo.");
        }
        String result = last.undo(library);             // if this throws, the command stays in history
        history.pop();
        return "Undid " + last.describe() + ": " + result;
    }

    /** Oldest first. */
    public List<String> getHistory() {
        List<String> lines = new ArrayList<>();
        history.descendingIterator().forEachRemaining(command -> lines.add(command.describe()));
        return lines;
    }
}

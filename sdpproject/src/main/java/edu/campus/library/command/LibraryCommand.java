package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

public interface LibraryCommand {
    String execute(LibraryService library);
}

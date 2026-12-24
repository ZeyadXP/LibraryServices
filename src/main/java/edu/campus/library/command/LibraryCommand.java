package edu.campus.library.command;

import edu.campus.library.service.LibraryService;

// added undo option
public interface LibraryCommand {
    String execute(LibraryService library);

    
    String undo(LibraryService library);

   
    String describe();
}

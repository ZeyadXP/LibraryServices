package edu.campus.library.event;

@FunctionalInterface
public interface LibraryObserver {
    void onLibraryEvent(LibraryEvent event);
}

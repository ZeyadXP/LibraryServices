package edu.campus.library.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// the new subject to the observers instead of libraryservices
public final class LibraryEventPublisher {
    private final List<LibraryObserver> observers = new ArrayList<>();

    public void addObserver(LibraryObserver observer) {
        observers.add(Objects.requireNonNull(observer, "Observer is required"));
    }

    public void publish(LibraryEvent event) {
        for (LibraryObserver observer : List.copyOf(observers)) {
            observer.onLibraryEvent(event);
        }
    }
}

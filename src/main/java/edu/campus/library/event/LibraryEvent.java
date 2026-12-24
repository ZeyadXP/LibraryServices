package edu.campus.library.event;

public record LibraryEvent(
        LibraryEventType type, String memberId, String itemId, String description) {
}

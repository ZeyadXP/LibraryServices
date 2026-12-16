package edu.campus.library.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ActivityLogObserver implements LibraryObserver {
    private final List<String> entries = new ArrayList<>();

    @Override
    public void onLibraryEvent(LibraryEvent event) {
        entries.add("%s | member %s | item %s | %s".formatted(
                event.type(), event.memberId(), event.itemId(), event.description()));
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }
}

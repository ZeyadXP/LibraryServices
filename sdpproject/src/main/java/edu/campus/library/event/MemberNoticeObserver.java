package edu.campus.library.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MemberNoticeObserver implements LibraryObserver {
    private final List<String> notices = new ArrayList<>();

    @Override
    public void onLibraryEvent(LibraryEvent event) {
        notices.add("To %s: %s".formatted(event.memberId(), event.description()));
    }

    public List<String> getNotices() {
        return Collections.unmodifiableList(notices);
    }
}

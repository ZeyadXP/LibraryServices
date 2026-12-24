package edu.campus.library.service;

import edu.campus.library.model.LibraryItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Catalog {
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();

    void add(LibraryItem item) {
        if (items.putIfAbsent(item.getId(), item) != null) {
            throw new LibraryOperationException("Item ID already exists: " + item.getId());
        }
    }

    LibraryItem require(String itemId) {
        LibraryItem item = items.get(itemId);
        if (item == null) {
            throw new LibraryOperationException("Unknown item ID: " + itemId);
        }
        return item;
    }

    List<LibraryItem> list() {
        return List.copyOf(items.values());
    }

    List<LibraryItem> search(String query) {
        if (query == null || query.isBlank()) {
            return list();
        }
        String normalized = query.trim().toLowerCase();
        return items.values().stream()
                .filter(item -> item.getId().toLowerCase().contains(normalized)
                        || item.getTitle().toLowerCase().contains(normalized)
                        || item.getType().name().toLowerCase().contains(normalized))
                .toList();
    }
}

package ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

final class GameplayMessageLog {

    private final int capacity;
    private final Deque<String> messages = new ArrayDeque<>();

    GameplayMessageLog(final int newCapacity) {
        if (newCapacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        capacity = newCapacity;
    }

    void add(final String message) {
        if (message == null || message.trim().isEmpty()) {
            return;
        }
        if (messages.size() == capacity) {
            messages.removeFirst();
        }
        messages.addLast(message);
    }

    List<String> getMessages() {
        return new ArrayList<>(messages);
    }
}


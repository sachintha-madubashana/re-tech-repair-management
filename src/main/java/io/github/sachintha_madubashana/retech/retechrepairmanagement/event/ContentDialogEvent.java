package io.github.sachintha_madubashana.retech.retechrepairmanagement.event;

import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;

public class ContentDialogEvent extends Event {
    public static final EventType<ContentDialogEvent> CONTENT_DIALOG = new EventType<>(Event.ANY, "CONTENT_DIALOG");

    private final transient Node content;

    public ContentDialogEvent(Node content) {
        super(CONTENT_DIALOG);
        this.content = content;
    }

    public Node getContent() {
        return content;
    }
}
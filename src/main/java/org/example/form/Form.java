package org.example.form;

import org.example.event.Event;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Form {
    private UUID id;
    private Event event;
    private String title;
    private Instant createdAt;
    private List<FormField> fields = new ArrayList<>();

    public Form(Event event, String title) {
        this.event = event;
        this.title = title;
    }

}

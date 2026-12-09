package org.example.form;

import org.example.event.Event;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FormBuilder {

    private final Event event;
    private final String title;
    private final Instant closesAt;
    private final List<FormField> fields = new ArrayList<>();
    private final Set<String> keys = new HashSet<>();

    public FormBuilder(Event event, String title, Instant closesAt) {
        this.event = event;
        this.title = title;
        this.closesAt = closesAt;
    }

    public FormBuilder addNameField() {
        return addTextField("name", "Naam", true);
    }

    public FormBuilder addEmailField() {
        return add(new FormField("email", "E-mailadres", FieldType.EMAIL, true));
    }

    public FormBuilder addTextField(String key, String label, boolean required) {
        return add(new FormField(key, label, FieldType.TEXT, required));
    }

    public FormBuilder addNumberField(String key, String label, boolean required) {
        return add(new FormField(key, label, FieldType.NUMBER, required));
    }

    public FormBuilder addDateField(String key, String label, boolean required) {
        return add(new FormField(key, label, FieldType.DATE, required));
    }

    public FormBuilder addChoiceField(String key, String label, boolean required, List<String> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("Choice field '" + key + "' needs at least one option");
        }
        return add(new FormField(key, label, FieldType.CHOICE, required, options));
    }

    public Form build() {
        if (fields.isEmpty()) {
            throw new IllegalStateException("A form needs at least one field");
        }
        Form form = new Form(event, title, closesAt);
        fields.forEach(form::addField);
        return form;
    }

    private FormBuilder add(FormField field) {
        if (!keys.add(field.getKey())) {
            throw new IllegalArgumentException("Duplicate field key '" + field.getKey() + "'");
        }
        fields.add(field);
        return this;
    }
}

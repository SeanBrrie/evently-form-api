package org.example.form;

import java.util.List;
import java.util.UUID;

public class FormField {
    private UUID id;
    private Form form;
    private String key;
    private String label;
    private FieldType type;
    private boolean required;

    public FormField(String key, String label, FieldType type, boolean required, int position, List<String> options) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.required = required;
    }
}

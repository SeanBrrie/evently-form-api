package org.example.form;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "form_fields")
public class FormField {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    // "key" is a reserved word in some databases, so the column gets a different name.
    @Column(name = "field_key", nullable = false)
    private String key;

    @Column(nullable = false)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldType type;

    private boolean required;

    private int position;

    /** The allowed answers; only used by CHOICE fields. */
    @ElementCollection
    @CollectionTable(name = "form_field_options", joinColumns = @JoinColumn(name = "form_field_id"))
    @OrderColumn(name = "option_index")
    @Column(name = "option_value", nullable = false)
    private List<String> options = new ArrayList<>();

    // Required by JPA; not meant to be used by application code.
    protected FormField() {
    }

    public FormField(String key, String label, FieldType type, boolean required) {
        this(key, label, type, required, List.of());
    }

    public FormField(String key, String label, FieldType type, boolean required, List<String> options) {
        this.key = key;
        this.label = label;
        this.type = type;
        this.required = required;
        this.options = new ArrayList<>(options);
    }

    /** Called by {@link Form#addField(FormField)}, which owns the field order. */
    void attachTo(Form form, int position) {
        this.form = form;
        this.position = position;
    }

    public UUID getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public FieldType getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }

    public int getPosition() {
        return position;
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }
}

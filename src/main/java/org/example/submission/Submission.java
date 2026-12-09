package org.example.submission;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.example.form.Form;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    /** The answers by field key, stored as text; they are validated against the form's fields first. */
    @ElementCollection
    @CollectionTable(name = "submission_answers", joinColumns = @JoinColumn(name = "submission_id"))
    @MapKeyColumn(name = "field_key")
    @Column(name = "answer_value", nullable = false)
    private Map<String, String> answers = new LinkedHashMap<>();

    @Column(nullable = false, updatable = false)
    private Instant submittedAt;

    // Required by JPA; not meant to be used by application code.
    protected Submission() {
    }

    public Submission(Form form, Map<String, String> answers) {
        this.form = form;
        this.answers = new LinkedHashMap<>(answers);
    }

    @PrePersist
    void onCreate() {
        this.submittedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public Form getForm() {
        return form;
    }

    public Map<String, String> getAnswers() {
        return Collections.unmodifiableMap(answers);
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }
}

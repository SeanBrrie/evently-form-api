package org.example.submission;

import org.example.form.Form;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class Submission {
    private UUID id;
    private Form form;
    private Map<String, Object> answers;
    private Instant submittedAt;

    public Submission(Form form, Map<String, Object> answers) {
        this.form = form;
        this.answers = new LinkedHashMap<>(answers);
    }

}

package org.example.submission;

import org.example.form.Form;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    void deleteByForm(Form form);
}

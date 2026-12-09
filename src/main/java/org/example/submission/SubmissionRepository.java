package org.example.submission;

import org.example.form.Form;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

    // Loads the answers in the same query, so listing N submissions doesn't run N extra queries.
    @EntityGraph(attributePaths = "answers")
    List<Submission> findByFormOrderBySubmittedAtAsc(Form form);

    void deleteByForm(Form form);
}

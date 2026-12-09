package org.example.submission;

import org.example.event.Event;
import org.example.event.EventType;
import org.example.form.Form;
import org.example.form.FormBuilder;
import org.example.submission.exception.InvalidSubmissionException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubmissionValidatorTest {

    private final SubmissionValidator validator = new SubmissionValidator();

    private final Form form = new FormBuilder(
            new Event("Borrel", null, OffsetDateTime.now(), EventType.BORREL),
            "Sign-up",
            Instant.now().plus(7, ChronoUnit.DAYS))
            .addNameField()
            .addEmailField()
            .addDateField("dateOfBirth", "Geboortedatum", true)
            .addNumberField("guests", "Aantal introducés", false)
            .addChoiceField("drink", "Voorkeur drankje", false, List.of("bier", "wijn"))
            .build();

    @Test
    void acceptsValidAnswersAndReturnsThemAsText() {
        Map<String, String> result = validator.validate(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", "1990-05-01",
                "guests", 2,
                "drink", "bier"));

        assertThat(result).containsEntry("guests", "2").containsEntry("drink", "bier").hasSize(5);
    }

    @Test
    void optionalFieldsMayBeLeftOut() {
        Map<String, String> result = validator.validate(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", "1990-05-01"));

        assertThat(result).containsOnlyKeys("name", "email", "dateOfBirth");
    }

    @Test
    void rejectsMissingAndBlankRequiredFields() {
        assertThatThrownBy(() -> validator.validate(form, Map.of("name", "  ")))
                .isInstanceOfSatisfying(InvalidSubmissionException.class, e -> assertThat(e.getErrors())
                        .containsOnlyKeys("name", "email", "dateOfBirth")
                        .containsEntry("name", "is required"));
    }

    @Test
    void reportsEveryWrongTypeAndUnknownFieldAtOnce() {
        assertThatThrownBy(() -> validator.validate(form, Map.of(
                "name", 42,
                "email", "not-an-email",
                "dateOfBirth", "01-05-1990",
                "guests", "a few",
                "drink", "cola",
                "shoeSize", "44")))
                .isInstanceOfSatisfying(InvalidSubmissionException.class, e -> assertThat(e.getErrors())
                        .containsEntry("name", "must be text")
                        .containsEntry("email", "must be a valid email address")
                        .containsEntry("dateOfBirth", "must be a date in the format yyyy-MM-dd")
                        .containsEntry("guests", "must be a number")
                        .containsEntry("drink", "must be one of [bier, wijn]")
                        .containsEntry("shoeSize", "is not a field of this form"));
    }
}

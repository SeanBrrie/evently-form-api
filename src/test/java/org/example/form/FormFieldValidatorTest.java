package org.example.form;

import org.example.event.Event;
import org.example.event.EventType;
import org.example.validation.ChoiceFieldValidator;
import org.example.validation.DateFieldValidator;
import org.example.validation.EmailFieldValidator;
import org.example.validation.NumberFieldValidator;
import org.example.validation.TextFieldValidator;
import org.example.validation.FieldErrorCode;
import org.example.validation.FieldValidationError;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

class FormFieldValidatorTest {

    private final FormFieldValidator validator = new FormFieldValidator(List.of(
            new TextFieldValidator(),
            new EmailFieldValidator(),
            new NumberFieldValidator(),
            new DateFieldValidator(),
            new ChoiceFieldValidator()));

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
    void acceptsValidAnswers() {
        List<FieldValidationError> errors = validator.validate(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", "1990-05-01",
                "guests", 2,
                "drink", "bier"));

        assertThat(errors).isEmpty();
    }

    @Test
    void optionalFieldsMayBeLeftOut() {
        List<FieldValidationError> errors = validator.validate(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", "1990-05-01"));

        assertThat(errors).isEmpty();
    }

    @Test
    void rejectsMissingAndBlankRequiredFields() {
        List<FieldValidationError> errors = validator.validate(form, Map.of("name", "  "));

        assertThat(errors).extracting(FieldValidationError::field, FieldValidationError::code).containsExactly(
                tuple("name", FieldErrorCode.REQUIRED),
                tuple("email", FieldErrorCode.REQUIRED),
                tuple("dateOfBirth", FieldErrorCode.REQUIRED));
    }

    @Test
    void reportsEveryProblemAtOnceInFormOrder() {
        List<FieldValidationError> errors = validator.validate(form, Map.of(
                "name", 42,
                "email", "not-an-email",
                "dateOfBirth", "2027-02-30",
                "guests", "a few",
                "drink", "cola",
                "shoeSize", "44"));

        assertThat(errors).extracting(FieldValidationError::field, FieldValidationError::code).containsExactly(
                tuple("name", FieldErrorCode.INVALID_TYPE),
                tuple("email", FieldErrorCode.INVALID_FORMAT),
                tuple("dateOfBirth", FieldErrorCode.INVALID_FORMAT),
                tuple("guests", FieldErrorCode.INVALID_FORMAT),
                tuple("drink", FieldErrorCode.INVALID_OPTION),
                tuple("shoeSize", FieldErrorCode.UNKNOWN_FIELD));
    }

    @Test
    void separatesAWrongTypeFromAWrongFormat() {
        List<FieldValidationError> errors = validator.validate(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", 19900501,
                "guests", true,
                "drink", 1));

        assertThat(errors).extracting(FieldValidationError::field, FieldValidationError::code).containsExactly(
                tuple("dateOfBirth", FieldErrorCode.INVALID_TYPE),
                tuple("guests", FieldErrorCode.INVALID_TYPE),
                tuple("drink", FieldErrorCode.INVALID_TYPE));
    }

    @Test
    void normalizesAnswersForStorage() {
        Map<String, String> normalized = validator.normalize(form, Map.of(
                "name", "  Sean ",
                "email", "sean@example.com",
                "dateOfBirth", " 1990-05-01",
                "guests", "2.50",
                "drink", " wijn "));

        assertThat(normalized).containsExactly(
                Map.entry("name", "Sean"),
                Map.entry("email", "sean@example.com"),
                Map.entry("dateOfBirth", "1990-05-01"),
                Map.entry("guests", "2.5"),
                Map.entry("drink", "wijn"));
    }

    @Test
    void leavesSkippedOptionalFieldsOutOfTheNormalizedAnswers() {
        Map<String, String> normalized = validator.normalize(form, Map.of(
                "name", "Sean",
                "email", "sean@example.com",
                "dateOfBirth", "1990-05-01",
                "drink", ""));

        assertThat(normalized).containsOnlyKeys("name", "email", "dateOfBirth");
    }

    @Test
    void refusesToStartWhenAFieldTypeHasNoValidator() {
        assertThatThrownBy(() -> new FormFieldValidator(List.of(new TextFieldValidator())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageStartingWith("No validator for field type");
    }
}

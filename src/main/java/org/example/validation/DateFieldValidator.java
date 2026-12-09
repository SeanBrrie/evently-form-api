package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Accepts ISO dates (yyyy-MM-dd). LocalDate.parse is strict, so 2027-02-30 is rejected.
 */
@Component
public class DateFieldValidator implements FieldValidator {

    @Override
    public FieldType supports() {
        return FieldType.DATE;
    }

    @Override
    public Optional<FieldValidationError> validate(FormField field, Object value) {
        if (!(value instanceof String text)) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_TYPE,
                    "Must be a date string"));
        }
        try {
            LocalDate.parse(text.trim());
            return Optional.empty();
        } catch (DateTimeParseException e) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_FORMAT,
                    "Must be a valid date in the format yyyy-MM-dd"));
        }
    }

    @Override
    public String normalize(Object value) {
        return LocalDate.parse(((String) value).trim()).toString();
    }
}

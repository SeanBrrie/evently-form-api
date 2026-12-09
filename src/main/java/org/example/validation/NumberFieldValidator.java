package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Accepts a JSON number (2) or a numeric string ("2"), since form inputs often send numbers as text.
 */
@Component
public class NumberFieldValidator implements FieldValidator {

    @Override
    public FieldType supports() {
        return FieldType.NUMBER;
    }

    @Override
    public Optional<FieldValidationError> validate(FormField field, Object value) {
        if (value instanceof Number) {
            return Optional.empty();
        }
        if (!(value instanceof String text)) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_TYPE,
                    "Must be a number"));
        }
        try {
            new BigDecimal(text.trim());
            return Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_FORMAT,
                    "Must be a valid number"));
        }
    }

    /** Stores one spelling per number: "2.50", 2.5 and "2.5" all become "2.5". */
    @Override
    public String normalize(Object value) {
        return new BigDecimal(value.toString().trim()).stripTrailingZeros().toPlainString();
    }
}

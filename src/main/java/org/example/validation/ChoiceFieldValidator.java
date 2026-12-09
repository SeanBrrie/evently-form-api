package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Accepts one of the field's options, matched exactly (after trimming), so "Bier" is not "bier".
 */
@Component
public class ChoiceFieldValidator implements FieldValidator {

    @Override
    public FieldType supports() {
        return FieldType.CHOICE;
    }

    @Override
    public Optional<FieldValidationError> validate(FormField field, Object value) {
        if (!(value instanceof String text)) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_TYPE,
                    "Must be one of the options as text"));
        }
        if (!field.getOptions().contains(text.trim())) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_OPTION,
                    "Must be one of " + field.getOptions()));
        }
        return Optional.empty();
    }

    @Override
    public String normalize(Object value) {
        return ((String) value).trim();
    }
}

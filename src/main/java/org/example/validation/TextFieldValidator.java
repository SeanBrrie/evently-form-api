package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TextFieldValidator implements FieldValidator {

    @Override
    public FieldType supports() {
        return FieldType.TEXT;
    }

    @Override
    public Optional<FieldValidationError> validate(FormField field, Object value) {
        if (!(value instanceof String)) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_TYPE, "Must be text"));
        }
        return Optional.empty();
    }

    @Override
    public String normalize(Object value) {
        return ((String) value).trim();
    }
}

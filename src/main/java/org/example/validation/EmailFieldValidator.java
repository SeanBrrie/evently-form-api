package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Accepts something@something.something. Deliberately simple: the only real check is sending a mail.
 */
@Component
public class EmailFieldValidator implements FieldValidator {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    public FieldType supports() {
        return FieldType.EMAIL;
    }

    @Override
    public Optional<FieldValidationError> validate(FormField field, Object value) {
        if (!(value instanceof String text)) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_TYPE,
                    "Must be an email address string"));
        }
        if (!EMAIL.matcher(text.trim()).matches()) {
            return Optional.of(new FieldValidationError(field.getKey(), FieldErrorCode.INVALID_FORMAT,
                    "Must be a valid email address"));
        }
        return Optional.empty();
    }

    @Override
    public String normalize(Object value) {
        return ((String) value).trim();
    }
}

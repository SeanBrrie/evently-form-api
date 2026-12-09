package org.example.validation;

import org.example.form.FieldType;
import org.example.form.FormField;

import java.util.Optional;

/** Checks and normalizes non-empty answers for one field type. Each field type has exactly one implementation. */
public interface FieldValidator {

    FieldType supports();

    /** Returns the error, or empty when the value fits the field. */
    Optional<FieldValidationError> validate(FormField field, Object value);

    /** Returns the value in the form it is stored in. Only called with values that passed {@link #validate}. */
    String normalize(Object value);
}

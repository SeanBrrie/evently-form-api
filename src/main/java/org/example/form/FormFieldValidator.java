package org.example.form;

import org.example.validation.FieldErrorCode;
import org.example.validation.FieldValidationError;
import org.example.validation.FieldValidator;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class FormFieldValidator {

    private final Map<FieldType, FieldValidator> validators = new EnumMap<>(FieldType.class);

    public FormFieldValidator(List<FieldValidator> fieldValidators) {
        for (FieldValidator validator : fieldValidators) {
            if (validators.put(validator.supports(), validator) != null) {
                throw new IllegalStateException("More than one validator for field type " + validator.supports());
            }
        }
        for (FieldType type : FieldType.values()) {
            if (!validators.containsKey(type)) {
                throw new IllegalStateException("No validator for field type " + type);
            }
        }
    }

    /** Returns every problem with the answers, in form order; empty when all answers are valid. */
    public List<FieldValidationError> validate(Form form, Map<String, Object> answers) {
        List<FieldValidationError> errors = new ArrayList<>();

        for (FormField field : form.getFields()) {
            Object answer = answers.get(field.getKey());
            if (isEmpty(answer)) {
                if (field.isRequired()) {
                    errors.add(new FieldValidationError(field.getKey(), FieldErrorCode.REQUIRED, "Is required"));
                }
                continue;
            }
            validators.get(field.getType()).validate(field, answer).ifPresent(errors::add);
        }

        Set<String> keys = form.getFields().stream().map(FormField::getKey).collect(Collectors.toSet());
        answers.keySet().stream()
                .filter(key -> !keys.contains(key))
                .forEach(key -> errors.add(new FieldValidationError(key, FieldErrorCode.UNKNOWN_FIELD, "Is not a field of this form")));

        return errors;
    }

    /**
     * Returns the answers as they are stored, in form order; skipped optional fields are left out.
     * Only call this with answers that passed {@link #validate}.
     */
    public Map<String, String> normalize(Form form, Map<String, Object> answers) {
        Map<String, String> normalized = new LinkedHashMap<>();
        for (FormField field : form.getFields()) {
            Object answer = answers.get(field.getKey());
            if (!isEmpty(answer)) {
                normalized.put(field.getKey(), validators.get(field.getType()).normalize(answer));
            }
        }
        return normalized;
    }

    private static boolean isEmpty(Object answer) {
        return answer == null || (answer instanceof String text && text.isBlank());
    }
}

package org.example.submission;

import org.example.form.Form;
import org.example.form.FormField;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Checks a submission's answers against the form's fields: required fields must be filled in,
 * every answer must match its field type, and answers for unknown fields are rejected.
 */
@Component
public class SubmissionValidator {

    // Deliberately simple: something@something.something. Real validation means sending a mail.
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Returns the answers as text, ready to store.
     *
     * @throws InvalidSubmissionException with every problem found, not just the first
     */
    public Map<String, String> validate(Form form, Map<String, Object> answers) {
        Map<String, String> errors = new LinkedHashMap<>();
        Map<String, String> valid = new LinkedHashMap<>();

        for (FormField field : form.getFields()) {
            Object answer = answers.get(field.getKey());
            if (isEmpty(answer)) {
                if (field.isRequired()) {
                    errors.put(field.getKey(), "is required");
                }
                continue;
            }
            String error = checkType(field, answer);
            if (error != null) {
                errors.put(field.getKey(), error);
            } else {
                valid.put(field.getKey(), String.valueOf(answer).trim());
            }
        }

        Set<String> keys = form.getFields().stream().map(FormField::getKey).collect(Collectors.toSet());
        answers.keySet().stream()
                .filter(key -> !keys.contains(key))
                .forEach(key -> errors.put(key, "is not a field of this form"));

        if (!errors.isEmpty()) {
            throw new InvalidSubmissionException(errors);
        }
        return valid;
    }

    private static boolean isEmpty(Object answer) {
        return answer == null || (answer instanceof String text && text.isBlank());
    }

    /** Returns an error message, or null when the answer fits the field. */
    private static String checkType(FormField field, Object answer) {
        return switch (field.getType()) {
            case TEXT -> answer instanceof String ? null : "must be text";
            case EMAIL -> answer instanceof String text && EMAIL.matcher(text.trim()).matches()
                    ? null : "must be a valid email address";
            case NUMBER -> isNumber(answer) ? null : "must be a number";
            case DATE -> isDate(answer) ? null : "must be a date in the format yyyy-MM-dd";
            case CHOICE -> answer instanceof String text && field.getOptions().contains(text.trim())
                    ? null : "must be one of " + field.getOptions();
        };
    }

    private static boolean isNumber(Object answer) {
        if (answer instanceof Number) {
            return true;
        }
        if (answer instanceof String text) {
            try {
                new BigDecimal(text.trim());
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    private static boolean isDate(Object answer) {
        if (!(answer instanceof String text)) {
            return false;
        }
        try {
            LocalDate.parse(text.trim());
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}

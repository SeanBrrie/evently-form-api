package org.example.form.dto;

import org.example.form.FieldType;
import org.example.form.Form;
import org.example.form.FormField;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record FormResponseDto(
        UUID id,
        UUID eventId,
        String title,
        Instant closesAt,
        List<Field> fields
) {
    public record Field(
            String key,
            String label,
            FieldType type,
            boolean required,
            int position,
            List<String> options
    ) {
        static Field from(FormField field) {
            return new Field(
                    field.getKey(),
                    field.getLabel(),
                    field.getType(),
                    field.isRequired(),
                    field.getPosition(),
                    List.copyOf(field.getOptions())
            );
        }
    }

    public static FormResponseDto from(Form form) {
        return new FormResponseDto(
                form.getId(),
                form.getEvent().getId(),
                form.getTitle(),
                form.getClosesAt(),
                form.getFields().stream().map(Field::from).toList()
        );
    }
}

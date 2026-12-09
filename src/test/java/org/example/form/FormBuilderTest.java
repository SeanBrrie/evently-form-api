package org.example.form;

import org.example.event.Event;
import org.example.event.EventType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormBuilderTest {

    private final Event event = new Event("Test event", null, OffsetDateTime.now(), EventType.MEETUP);
    private final Instant closesAt = Instant.now().plus(7, ChronoUnit.DAYS);

    @Test
    void addsOnlyTheFieldsWhoseStepsAreCalled() {
        Form form = new FormBuilder(event, "Sign-up", closesAt)
                .addTextField("name", "Naam", true)
                .addEmailField("email", "E-mailadres", true)
                .addChoiceField("size", "T-shirt size", false, List.of("S", "M", "L"))
                .build();

        assertThat(form.getTitle()).isEqualTo("Sign-up");
        assertThat(form.getClosesAt()).isEqualTo(closesAt);
        assertThat(form.getFields()).extracting(FormField::getKey).containsExactly("name", "email", "size");
        assertThat(form.getFields()).extracting(FormField::getType)
                .containsExactly(FieldType.TEXT, FieldType.EMAIL, FieldType.CHOICE);
        assertThat(form.getFields()).extracting(FormField::getPosition).containsExactly(0, 1, 2);
        assertThat(form.getFields().get(2).getOptions()).containsExactly("S", "M", "L");
    }

    @Test
    void rejectsAFormWithoutFields() {
        assertThatThrownBy(() -> new FormBuilder(event, "Empty", closesAt).build())
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsDuplicateKeys() {
        FormBuilder builder = new FormBuilder(event, "Sign-up", closesAt).addTextField("name", "Naam", true);

        assertThatThrownBy(() -> builder.addTextField("name", "Name again", false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name");
    }

    @Test
    void rejectsAChoiceFieldWithoutOptions() {
        assertThatThrownBy(() -> new FormBuilder(event, "Sign-up", closesAt)
                .addChoiceField("size", "T-shirt size", true, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void formIsOpenOnlyBeforeClosesAt() {
        Form form = new FormBuilder(event, "Sign-up", closesAt).addTextField("name", "Naam", true).build();

        assertThat(form.isOpen(closesAt.minusSeconds(1))).isTrue();
        assertThat(form.isOpen(closesAt)).isFalse();
        assertThat(form.isOpen(closesAt.plusSeconds(1))).isFalse();
    }
}

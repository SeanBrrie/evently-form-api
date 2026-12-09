package org.example.form;

import org.example.event.Event;
import org.example.event.EventType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class FormDirectorTest {

    private final FormDirector director = new FormDirector();
    private final Instant closesAt = Instant.now().plus(1, ChronoUnit.DAYS);

    @Test
    void usesTheGivenTitleAndClosingTime() {
        Form form = buildFor(EventType.MEETUP);

        assertThat(form.getTitle()).isEqualTo("Custom title");
        assertThat(form.getClosesAt()).isEqualTo(closesAt);
    }

    @Test
    void workshopTemplate() {
        Form form = buildFor(EventType.WORKSHOP);

        assertThat(form.getFields())
                .extracting(FormField::getKey, FormField::getType, FormField::isRequired)
                .containsExactly(
                        tuple("name", FieldType.TEXT, true),
                        tuple("email", FieldType.EMAIL, true),
                        tuple("company", FieldType.TEXT, false),
                        tuple("experienceLevel", FieldType.CHOICE, true),
                        tuple("bringsLaptop", FieldType.CHOICE, true),
                        tuple("diet", FieldType.CHOICE, false),
                        tuple("question", FieldType.TEXT, false));
        assertThat(form.getFields().get(3).getOptions()).containsExactly("beginner", "gemiddeld", "gevorderd");
    }

    @Test
    void borrelTemplate() {
        Form form = buildFor(EventType.BORREL);

        assertThat(form.getFields())
                .extracting(FormField::getKey, FormField::getType, FormField::isRequired)
                .containsExactly(
                        tuple("name", FieldType.TEXT, true),
                        tuple("email", FieldType.EMAIL, true),
                        tuple("dateOfBirth", FieldType.DATE, true),
                        tuple("guests", FieldType.NUMBER, false),
                        tuple("drinkPreference", FieldType.CHOICE, false),
                        tuple("remarks", FieldType.TEXT, false));
    }

    @Test
    void meetupTemplate() {
        Form form = buildFor(EventType.MEETUP);

        assertThat(form.getFields())
                .extracting(FormField::getKey, FormField::getType, FormField::isRequired)
                .containsExactly(
                        tuple("name", FieldType.TEXT, true),
                        tuple("email", FieldType.EMAIL, true),
                        tuple("company", FieldType.TEXT, false),
                        tuple("role", FieldType.CHOICE, false),
                        tuple("referral", FieldType.CHOICE, false),
                        tuple("topic", FieldType.TEXT, false));
    }

    private Form buildFor(EventType type) {
        Event event = new Event("Test event", null, OffsetDateTime.now(), type);
        return director.build(event, "Custom title", closesAt);
    }
}

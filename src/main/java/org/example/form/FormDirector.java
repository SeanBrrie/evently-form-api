package org.example.form;

import org.example.event.Event;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class FormDirector {

    public Form build(Event event, String title, Instant closesAt) {
        FormBuilder builder = new FormBuilder(event, title, closesAt);
        return switch (event.getType()) {
            case WORKSHOP -> workshop(builder);
            case BORREL -> borrel(builder);
            case MEETUP -> meetup(builder);
        };
    }

    private Form workshop(FormBuilder builder) {
        return builder
                .addTextField("name", "Naam", true)
                .addEmailField("email", "E-mailadres", true)
                .addTextField("company", "Organisatie", false)
                .addChoiceField("experienceLevel", "Ervaringsniveau", true,
                        List.of("beginner", "gemiddeld", "gevorderd"))
                .addChoiceField("bringsLaptop", "Neem je een laptop mee?", true,
                        List.of("ja", "nee"))
                .addChoiceField("diet", "Dieetwensen", false,
                        List.of("geen", "vegetarisch", "veganistisch", "glutenvrij"))
                .addTextField("question", "Wat wil je leren?", false)
                .build();
    }

    private Form borrel(FormBuilder builder) {
        return builder
                .addTextField("name", "Naam", true)
                .addEmailField("email", "E-mailadres", true)
                .addDateField("dateOfBirth", "Geboortedatum", true)
                .addNumberField("guests", "Aantal introducés", false)
                .addChoiceField("drinkPreference", "Voorkeur drankje", false,
                        List.of("bier", "wijn", "fris", "alcoholvrij"))
                .addTextField("remarks", "Opmerkingen", false)
                .build();
    }

    private Form meetup(FormBuilder builder) {
        return builder
                .addTextField("name", "Naam", true)
                .addEmailField("email", "E-mailadres", true)
                .addTextField("company", "Bedrijf", false)
                .addChoiceField("role", "Functie", false,
                        List.of("developer", "designer", "product", "management", "student", "anders"))
                .addChoiceField("referral", "Hoe heb je ons gevonden?", false,
                        List.of("linkedin", "collega", "website", "anders"))
                .addTextField("topic", "Onderwerp voor een volgende meetup", false)
                .build();
    }
}

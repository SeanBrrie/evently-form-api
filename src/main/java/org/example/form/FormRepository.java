package org.example.form;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FormRepository extends JpaRepository<Form, UUID> {

    Optional<Form> findByEventId(UUID eventId);

    boolean existsByEventId(UUID eventId);
}

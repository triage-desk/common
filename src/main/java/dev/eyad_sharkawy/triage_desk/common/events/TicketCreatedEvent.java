package dev.eyad_sharkawy.triage_desk.common.events;

import dev.eyad_sharkawy.triage_desk.common.domain.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record TicketCreatedEvent(
        @NotNull UUID ticketId,
        @NotNull UUID tenantId,
        @NotNull UUID customerId,
        @NotBlank String customerEmail,
        @NotBlank String subject,
        @NotNull TicketPriority priority,
        @NotNull Instant createdAt,
        @NotNull Instant slaDueAt) {}

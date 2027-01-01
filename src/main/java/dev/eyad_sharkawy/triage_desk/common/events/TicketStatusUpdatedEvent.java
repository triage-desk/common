package dev.eyad_sharkawy.triage_desk.common.events;

import dev.eyad_sharkawy.triage_desk.common.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record TicketStatusUpdatedEvent(
        @NotNull UUID ticketId,
        @NotNull UUID tenantId,
        @NotNull TicketStatus previousStatus,
        @NotNull TicketStatus newStatus,
        @NotNull UUID updatedBy,
        @NotNull Instant updatedAt) {}

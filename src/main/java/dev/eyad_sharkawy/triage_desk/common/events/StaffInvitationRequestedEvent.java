package dev.eyad_sharkawy.triage_desk.common.events;

import dev.eyad_sharkawy.triage_desk.common.domain.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record StaffInvitationRequestedEvent(
        @NotNull UUID eventId,
        @NotNull UUID tenantId,
        @NotBlank String tenantName,
        @NotBlank String tenantSlug,
        @NotBlank @Email String recipientEmail,
        @NotNull UserRole role,
        @NotBlank String invitedByEmail,
        @NotBlank String invitationToken,
        @NotBlank String invitationLink,
        @NotNull Instant requestedAt,
        @NotNull Instant expiresAt) {}

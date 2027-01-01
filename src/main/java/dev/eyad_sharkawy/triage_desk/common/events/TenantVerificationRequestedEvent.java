package dev.eyad_sharkawy.triage_desk.common.events;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.NullMarked;

/** Immutable Kafka event requesting verification email delivery for pending tenant onboarding. */
@NullMarked
public record TenantVerificationRequestedEvent(
        @NotNull UUID eventId,
        @NotBlank String tenantName,
        @NotBlank String tenantSlug,
        @NotBlank @Email String recipientEmail,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String verificationToken,
        @NotBlank String verificationLink,
        @NotNull Instant requestedAt,
        @NotNull Instant expiresAt) {}

package dev.eyad_sharkawy.triage_desk.common.events;

import static org.assertj.core.api.Assertions.assertThat;

import dev.eyad_sharkawy.triage_desk.common.domain.TicketPriority;
import dev.eyad_sharkawy.triage_desk.common.domain.TicketStatus;
import dev.eyad_sharkawy.triage_desk.common.dto.ValidationErrorDetail;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CommonEventsAndEnumsTest {

    @Test
    void shouldInstantiateEvents() {
        UUID ticketId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        UUID agentId = UUID.randomUUID();
        Instant now = Instant.now();

        var created =
                new TicketCreatedEvent(
                        ticketId,
                        tenantId,
                        customerId,
                        "customer@example.com",
                        "Test",
                        TicketPriority.HIGH,
                        now,
                        now.plusSeconds(3600));
        var assigned = new TicketAssignedEvent(ticketId, tenantId, agentId, now);
        var resolved = new TicketResolvedEvent(ticketId, tenantId, agentId, "Fixed", now);

        assertThat(created.ticketId()).isEqualTo(ticketId);
        assertThat(created.tenantId()).isEqualTo(tenantId);
        assertThat(created.customerId()).isEqualTo(customerId);
        assertThat(created.customerEmail()).isEqualTo("customer@example.com");
        assertThat(created.subject()).isEqualTo("Test");
        assertThat(created.priority()).isEqualTo(TicketPriority.HIGH);
        assertThat(created.createdAt()).isEqualTo(now);
        assertThat(created.slaDueAt()).isEqualTo(now.plusSeconds(3600));

        assertThat(assigned.ticketId()).isEqualTo(ticketId);
        assertThat(assigned.tenantId()).isEqualTo(tenantId);
        assertThat(assigned.agentId()).isEqualTo(agentId);
        assertThat(assigned.assignedAt()).isEqualTo(now);

        assertThat(resolved.ticketId()).isEqualTo(ticketId);
        assertThat(resolved.tenantId()).isEqualTo(tenantId);
        assertThat(resolved.resolvedBy()).isEqualTo(agentId);
        assertThat(resolved.resolutionSummary()).isEqualTo("Fixed");
        assertThat(resolved.resolvedAt()).isEqualTo(now);

        var verificationRequested =
                new TenantVerificationRequestedEvent(
                        "evt-1",
                        "Acme Corp",
                        "tenant_acme_123456",
                        "owner@acme.com",
                        "Jane",
                        "Doe",
                        "tok-123",
                        "http://localhost:4200/onboarding/verify?token=tok-123",
                        now,
                        now.plusSeconds(1800));
        assertThat(verificationRequested.eventId()).isEqualTo("evt-1");
        assertThat(verificationRequested.tenantSlug()).isEqualTo("tenant_acme_123456");
        assertThat(verificationRequested.recipientEmail()).isEqualTo("owner@acme.com");
        assertThat(verificationRequested.expiresAt()).isEqualTo(now.plusSeconds(1800));
    }

    @Test
    void shouldCoverEnums() {
        assertThat(TicketPriority.values())
                .containsExactly(
                        TicketPriority.NONE,
                        TicketPriority.LOW,
                        TicketPriority.MEDIUM,
                        TicketPriority.HIGH,
                        TicketPriority.URGENT);
        assertThat(TicketPriority.valueOf("HIGH")).isEqualTo(TicketPriority.HIGH);

        assertThat(TicketStatus.values())
                .containsExactly(
                        TicketStatus.OPEN,
                        TicketStatus.ASSIGNED,
                        TicketStatus.IN_PROGRESS,
                        TicketStatus.RESOLVED,
                        TicketStatus.CLOSED);
        assertThat(TicketStatus.valueOf("OPEN")).isEqualTo(TicketStatus.OPEN);
    }

    @Test
    void shouldInstantiateValidationErrorDetail() {
        var detail = new ValidationErrorDetail("field", "message", "rejected");
        assertThat(detail.field()).isEqualTo("field");
        assertThat(detail.message()).isEqualTo("message");
        assertThat(detail.rejectedValue()).isEqualTo("rejected");
    }

    @Test
    void shouldExposeExpectedKafkaHeaderAndEventTypeConstants() {
        assertThat(KafkaEventHeaders.EVENT_TYPE).isEqualTo("X-Event-Type");
        assertThat(KafkaEventHeaders.TENANT_ID).isEqualTo("X-Tenant-ID");
        assertThat(KafkaEventHeaders.SOURCE_SERVICE).isEqualTo("X-Source-Service");

        assertThat(EventTypes.TENANT_VERIFICATION_REQUESTED)
                .isEqualTo("TenantVerificationRequested");
        assertThat(EventTypes.TICKET_CREATED).isEqualTo("TicketCreated");
        assertThat(EventTypes.TICKET_ASSIGNED).isEqualTo("TicketAssigned");
        assertThat(EventTypes.TICKET_RESOLVED).isEqualTo("TicketResolved");
    }
}

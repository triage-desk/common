package dev.eyad_sharkawy.triage_desk.common.events;

import static org.assertj.core.api.Assertions.assertThat;

import dev.eyad_sharkawy.triage_desk.common.domain.TicketPriority;
import dev.eyad_sharkawy.triage_desk.common.domain.TicketStatus;
import dev.eyad_sharkawy.triage_desk.common.domain.UserRole;
import dev.eyad_sharkawy.triage_desk.common.dto.ValidationErrorDetail;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CommonEventsAndEnumsTest {

    @Test
    void shouldInstantiateTicketEvents() {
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
    }

    @Test
    void shouldInstantiateTicketStatusUpdatedEvent() {
        UUID ticketId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        UUID agentId = UUID.randomUUID();
        Instant now = Instant.now();

        var statusUpdated =
                new TicketStatusUpdatedEvent(
                        ticketId,
                        tenantId,
                        TicketStatus.ASSIGNED,
                        TicketStatus.IN_PROGRESS,
                        agentId,
                        now);

        assertThat(statusUpdated.ticketId()).isEqualTo(ticketId);
        assertThat(statusUpdated.tenantId()).isEqualTo(tenantId);
        assertThat(statusUpdated.previousStatus()).isEqualTo(TicketStatus.ASSIGNED);
        assertThat(statusUpdated.newStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(statusUpdated.updatedBy()).isEqualTo(agentId);
        assertThat(statusUpdated.updatedAt()).isEqualTo(now);
    }

    @Test
    void shouldInstantiateTenantVerificationRequestedEvent() {
        UUID eventId = UUID.randomUUID();
        Instant now = Instant.now();
        String tenantName = "Acme Corp";
        String tenantSlug = "tenant_acme_123456";
        String ownerEmail = "owner@acme.com";
        String firstName = "Jane";
        String lastName = "Doe";
        String token = "tok-123";
        String link = "http://localhost:4200/onboarding/verify?token=tok-123";

        var verificationRequested =
                new TenantVerificationRequestedEvent(
                        eventId,
                        tenantName,
                        tenantSlug,
                        ownerEmail,
                        firstName,
                        lastName,
                        token,
                        link,
                        now,
                        now.plusSeconds(1800));

        assertThat(verificationRequested.eventId()).isEqualTo(eventId);
        assertThat(verificationRequested.tenantName()).isEqualTo(tenantName);
        assertThat(verificationRequested.tenantSlug()).isEqualTo(tenantSlug);
        assertThat(verificationRequested.recipientEmail()).isEqualTo(ownerEmail);
        assertThat(verificationRequested.firstName()).isEqualTo(firstName);
        assertThat(verificationRequested.lastName()).isEqualTo(lastName);
        assertThat(verificationRequested.verificationToken()).isEqualTo(token);
        assertThat(verificationRequested.verificationLink()).isEqualTo(link);
        assertThat(verificationRequested.requestedAt()).isEqualTo(now);
        assertThat(verificationRequested.expiresAt()).isEqualTo(now.plusSeconds(1800));
    }

    @Test
    void shouldInstantiateStaffInvitationRequestedEvent() {
        UUID eventId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();
        Instant now = Instant.now();
        String tenantName = "Acme Corp";
        String tenantSlug = "tenant_acme_123456";
        String ownerEmail = "owner@acme.com";
        String staffEmail = "support@acme.com";
        UserRole role = UserRole.SUPPORT_AGENT;
        String token = "tok-123";
        String link = "http://localhost:4200/invitations/accept?token=tok-123";

        var invitationRequested =
                new StaffInvitationRequestedEvent(
                        eventId,
                        tenantId,
                        tenantName,
                        tenantSlug,
                        staffEmail,
                        role,
                        ownerEmail,
                        token,
                        link,
                        now,
                        now.plusSeconds(1800));

        assertThat(invitationRequested.eventId()).isEqualTo(eventId);
        assertThat(invitationRequested.tenantId()).isEqualTo(tenantId);
        assertThat(invitationRequested.tenantName()).isEqualTo(tenantName);
        assertThat(invitationRequested.tenantSlug()).isEqualTo(tenantSlug);
        assertThat(invitationRequested.recipientEmail()).isEqualTo(staffEmail);
        assertThat(invitationRequested.role()).isEqualTo(role);
        assertThat(invitationRequested.invitedByEmail()).isEqualTo(ownerEmail);
        assertThat(invitationRequested.invitationToken()).isEqualTo(token);
        assertThat(invitationRequested.invitationLink()).isEqualTo(link);
        assertThat(invitationRequested.requestedAt()).isEqualTo(now);
        assertThat(invitationRequested.expiresAt()).isEqualTo(now.plusSeconds(1800));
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

        assertThat(UserRole.values())
                .containsExactly(
                        UserRole.TENANT_OWNER,
                        UserRole.TENANT_ADMIN,
                        UserRole.SUPPORT_AGENT,
                        UserRole.CUSTOMER_USER);
        assertThat(UserRole.valueOf("SUPPORT_AGENT")).isEqualTo(UserRole.SUPPORT_AGENT);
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
        assertThat(EventTypes.STAFF_INVITATION_REQUESTED).isEqualTo("StaffInvitationRequested");
        assertThat(EventTypes.TICKET_STATUS_UPDATED).isEqualTo("TicketStatusUpdated");
    }
}

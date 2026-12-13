package dev.eyad_sharkawy.triage_desk.common.events;

import org.jspecify.annotations.NullMarked;

/** Canonical event type identifiers published in Kafka {@code X-Event-Type} headers. */
@NullMarked
public final class EventTypes {

    public static final String TENANT_VERIFICATION_REQUESTED = "TenantVerificationRequested";
    public static final String TICKET_CREATED = "TicketCreated";
    public static final String TICKET_ASSIGNED = "TicketAssigned";
    public static final String TICKET_RESOLVED = "TicketResolved";

    private EventTypes() {}
}

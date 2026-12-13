package dev.eyad_sharkawy.triage_desk.common.events;

import org.jspecify.annotations.NullMarked;

/** Standard Kafka record header names shared across Triage Desk services. */
@NullMarked
public final class KafkaEventHeaders {

    public static final String EVENT_TYPE = "X-Event-Type";
    public static final String TENANT_ID = "X-Tenant-ID";
    public static final String SOURCE_SERVICE = "X-Source-Service";

    private KafkaEventHeaders() {}
}

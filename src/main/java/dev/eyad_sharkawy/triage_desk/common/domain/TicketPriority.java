package dev.eyad_sharkawy.triage_desk.common.domain;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

public enum TicketPriority {
    @JsonEnumDefaultValue
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

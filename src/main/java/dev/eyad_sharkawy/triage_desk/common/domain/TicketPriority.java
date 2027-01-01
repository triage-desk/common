package dev.eyad_sharkawy.triage_desk.common.domain;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import org.jspecify.annotations.NullMarked;

@NullMarked
public enum TicketPriority {
    @JsonEnumDefaultValue
    NONE,
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

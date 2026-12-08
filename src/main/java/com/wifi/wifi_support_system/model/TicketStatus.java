package com.wifi.wifi_support_system.model;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Complaint status lifecycle.
 *
 * OPEN -> ASSIGNED -> IN_PROGRESS -> TECHNICIAN_ASSIGNED -> RESOLVED -> CLOSED
 * Basic issues can go straight to RESOLVED without a technician.
 * The customer may CANCEL any time before RESOLVED.
 * There is no reopening, escalation or scheduling.
 */
public enum TicketStatus {
    OPEN, ASSIGNED, IN_PROGRESS, TECHNICIAN_ASSIGNED, RESOLVED, CLOSED, CANCELLED;

    /** Statuses that count as an "active" complaint (used by the duplicate-complaint rule). */
    public static final List<String> ACTIVE = List.of("OPEN", "ASSIGNED", "IN_PROGRESS", "TECHNICIAN_ASSIGNED");

    /** Allowed transitions: current status -> set of statuses it may move to. */
    private static final Map<TicketStatus, Set<TicketStatus>> ALLOWED = Map.of(
            OPEN, EnumSet.of(ASSIGNED, CANCELLED),
            ASSIGNED, EnumSet.of(IN_PROGRESS, TECHNICIAN_ASSIGNED, RESOLVED, CANCELLED),
            IN_PROGRESS, EnumSet.of(TECHNICIAN_ASSIGNED, RESOLVED, CANCELLED),
            TECHNICIAN_ASSIGNED, EnumSet.of(RESOLVED, CANCELLED),
            RESOLVED, EnumSet.of(CLOSED),
            CLOSED, EnumSet.noneOf(TicketStatus.class),
            CANCELLED, EnumSet.noneOf(TicketStatus.class));

    public boolean canMoveTo(TicketStatus next) {
        return ALLOWED.get(this).contains(next);
    }

    public boolean isActive() {
        return ACTIVE.contains(name());
    }
}

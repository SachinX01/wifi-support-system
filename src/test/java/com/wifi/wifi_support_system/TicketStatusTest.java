package com.wifi.wifi_support_system;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.wifi.wifi_support_system.model.TicketStatus;

/** Unit tests for the complaint status lifecycle rules (no database needed). */
class TicketStatusTest {

    @Test
    void normalWorkflowIsAllowed() {
        assertTrue(TicketStatus.OPEN.canMoveTo(TicketStatus.ASSIGNED));
        assertTrue(TicketStatus.ASSIGNED.canMoveTo(TicketStatus.IN_PROGRESS));
        assertTrue(TicketStatus.IN_PROGRESS.canMoveTo(TicketStatus.TECHNICIAN_ASSIGNED));
        assertTrue(TicketStatus.TECHNICIAN_ASSIGNED.canMoveTo(TicketStatus.RESOLVED));
        assertTrue(TicketStatus.RESOLVED.canMoveTo(TicketStatus.CLOSED));
    }

    @Test
    void basicIssueCanBeResolvedWithoutTechnician() {
        assertTrue(TicketStatus.IN_PROGRESS.canMoveTo(TicketStatus.RESOLVED));
    }

    @Test
    void cancelOnlyBeforeResolution() {
        assertTrue(TicketStatus.OPEN.canMoveTo(TicketStatus.CANCELLED));
        assertTrue(TicketStatus.TECHNICIAN_ASSIGNED.canMoveTo(TicketStatus.CANCELLED));
        assertFalse(TicketStatus.RESOLVED.canMoveTo(TicketStatus.CANCELLED));
        assertFalse(TicketStatus.CLOSED.canMoveTo(TicketStatus.CANCELLED));
    }

    @Test
    void noReopening() {
        for (TicketStatus s : TicketStatus.values()) {
            assertFalse(TicketStatus.RESOLVED.canMoveTo(s) && s != TicketStatus.CLOSED);
            assertFalse(TicketStatus.CLOSED.canMoveTo(s));
            assertFalse(TicketStatus.CANCELLED.canMoveTo(s));
        }
    }

    @Test
    void cannotSkipAgentAssignment() {
        assertFalse(TicketStatus.OPEN.canMoveTo(TicketStatus.RESOLVED));
        assertFalse(TicketStatus.OPEN.canMoveTo(TicketStatus.TECHNICIAN_ASSIGNED));
        assertFalse(TicketStatus.OPEN.canMoveTo(TicketStatus.CLOSED));
    }

    @Test
    void activeStatusesMatchDuplicateRule() {
        assertTrue(TicketStatus.OPEN.isActive());
        assertTrue(TicketStatus.ASSIGNED.isActive());
        assertTrue(TicketStatus.IN_PROGRESS.isActive());
        assertTrue(TicketStatus.TECHNICIAN_ASSIGNED.isActive());
        assertFalse(TicketStatus.RESOLVED.isActive());
        assertFalse(TicketStatus.CLOSED.isActive());
        assertFalse(TicketStatus.CANCELLED.isActive());
    }
}

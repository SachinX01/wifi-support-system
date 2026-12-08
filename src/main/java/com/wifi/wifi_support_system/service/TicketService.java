package com.wifi.wifi_support_system.service;

import java.util.List;
import java.util.Set;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wifi.wifi_support_system.exception.BadRequestException;
import com.wifi.wifi_support_system.exception.DuplicateComplaintException;
import com.wifi.wifi_support_system.exception.ForbiddenException;
import com.wifi.wifi_support_system.exception.InvalidStatusTransitionException;
import com.wifi.wifi_support_system.exception.NotFoundException;
import com.wifi.wifi_support_system.model.Agent;
import com.wifi.wifi_support_system.model.Category;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Priority;
import com.wifi.wifi_support_system.model.Role;
import com.wifi.wifi_support_system.model.Technician;
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketHistory;
import com.wifi.wifi_support_system.model.TicketStatus;
import com.wifi.wifi_support_system.repository.AgentRepository;
import com.wifi.wifi_support_system.repository.CategoryRepository;
import com.wifi.wifi_support_system.repository.TechnicianRepository;
import com.wifi.wifi_support_system.repository.TicketHistoryRepository;
import com.wifi.wifi_support_system.repository.TicketRepository;

/**
 * Complaint registration, assignment, status management, remarks and history.
 * All business rules of the complaint workflow live in this class.
 * Every change to a ticket is saved in ticket_history inside the same transaction.
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketHistoryRepository historyRepository;
    private final CategoryRepository categoryRepository;
    private final AgentRepository agentRepository;
    private final TechnicianRepository technicianRepository;

    public TicketService(TicketRepository ticketRepository, TicketHistoryRepository historyRepository,
            CategoryRepository categoryRepository, AgentRepository agentRepository,
            TechnicianRepository technicianRepository) {
        this.ticketRepository = ticketRepository;
        this.historyRepository = historyRepository;
        this.categoryRepository = categoryRepository;
        this.agentRepository = agentRepository;
        this.technicianRepository = technicianRepository;
    }

    // =====================================================================
    // CUSTOMER
    // =====================================================================

    /** Customer submits a complaint. Prevents duplicate active complaints in the same category. */
    @Transactional
    public int createTicket(LoginUser customer, Integer categoryId, String description, String priorityText) {
        if (categoryId == null) {
            throw new BadRequestException("Please select a category.");
        }
        String desc = Validator.required(description, "Description");
        Priority priority = parsePriority(priorityText);

        Category category = categoryRepository.findById(categoryId)
                .filter(Category::isActive)
                .orElseThrow(() -> new BadRequestException("Selected category is not available."));

        // Business rule: only one ACTIVE complaint per customer per category
        if (ticketRepository.countActiveForCustomerAndCategory(customer.getId(), categoryId) > 0) {
            throw duplicateError(category);
        }

        int ticketId;
        try {
            ticketId = ticketRepository.save(new Ticket(customer.getId(), categoryId, desc, priority.name()));
        } catch (DuplicateKeyException e) {
            // Safety net: the partial unique index in schema.sql blocks two simultaneous submits
            throw duplicateError(category);
        }

        addHistory(ticketId, "CREATED", null, TicketStatus.OPEN.name(), "Complaint submitted", customer, true);
        return ticketId;
    }

    public List<Ticket> getCustomerTickets(LoginUser customer) {
        return ticketRepository.findByCustomer(customer.getId());
    }

    /** Customer may cancel only before the complaint is resolved. */
    @Transactional
    public void cancelByCustomer(LoginUser customer, int ticketId) {
        Ticket t = findTicket(ticketId);
        if (t.getCustomerId() != customer.getId()) {
            throw new ForbiddenException("You can cancel only your own complaints.");
        }
        changeStatusInternal(t, TicketStatus.CANCELLED, "Cancelled by customer", customer, "CANCELLED");
    }

    // =====================================================================
    // VIEWING (all roles)
    // =====================================================================

    /** Ticket details, after checking that this user may see the ticket. */
    public Ticket getTicketForUser(LoginUser user, int ticketId) {
        Ticket t = findTicket(ticketId);
        checkCanView(user, t);
        boolean customerOnly = user.getRole() == Role.CUSTOMER;
        historyRepository.findLatestResolution(ticketId, customerOnly).ifPresent(t::setResolutionRemarks);
        return t;
    }

    /** History: customers see only customer-visible entries; employees see everything. */
    public List<TicketHistory> getHistoryForUser(LoginUser user, int ticketId) {
        Ticket t = findTicket(ticketId);
        checkCanView(user, t);
        if (user.getRole() == Role.CUSTOMER) {
            return historyRepository.findCustomerVisibleByTicket(ticketId);
        }
        return historyRepository.findByTicket(ticketId);
    }

    public List<Ticket> getUnassignedTickets() {
        return ticketRepository.findUnassigned();
    }

    public List<Ticket> getAgentTickets(LoginUser agent) {
        return ticketRepository.findByAgent(agent.getId());
    }

    public List<Ticket> getTechnicianJobs(LoginUser technician) {
        return ticketRepository.findByTechnician(technician.getId());
    }

    public List<Ticket> getAllTickets(String status) {
        if (status == null || status.isBlank()) {
            return ticketRepository.findAll();
        }
        return ticketRepository.findByStatus(parseStatus(status).name());
    }

    // =====================================================================
    // ASSIGNMENT
    // =====================================================================

    /** Support agent picks an unassigned (OPEN) complaint. */
    @Transactional
    public void pickTicket(LoginUser agent, int ticketId) {
        findTicket(ticketId);
        int updated = ticketRepository.pickTicket(ticketId, agent.getId());
        if (updated == 0) {
            throw new InvalidStatusTransitionException("This complaint is no longer available to pick.");
        }
        addHistory(ticketId, "AGENT_ASSIGNED", "OPEN", "ASSIGNED",
                "Support agent " + agent.getName() + " picked the complaint", agent, true);
    }

    /** Admin assigns (or re-assigns) a support agent. */
    @Transactional
    public void assignAgent(LoginUser admin, int ticketId, Integer agentId) {
        Ticket t = findTicket(ticketId);
        if (agentId == null) {
            throw new BadRequestException("Please select a support agent.");
        }
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new NotFoundException("Agent " + agentId + " not found."));
        TicketStatus current = TicketStatus.valueOf(t.getStatus());

        if (current == TicketStatus.OPEN) {
            ticketRepository.assignAgent(ticketId, agentId, TicketStatus.ASSIGNED.name());
            addHistory(ticketId, "AGENT_ASSIGNED", "OPEN", "ASSIGNED",
                    "Support agent " + agent.getName() + " assigned by admin", admin, true);
        } else if (current.isActive()) {
            // Re-assignment keeps the current status
            ticketRepository.assignAgent(ticketId, agentId, current.name());
            addHistory(ticketId, "AGENT_CHANGED", current.name(), current.name(),
                    "Support agent changed to " + agent.getName(), admin, true);
        } else {
            throw new InvalidStatusTransitionException("Cannot assign an agent to a " + current + " complaint.");
        }
    }

    /** Admin or the assigned agent assigns ONE technician (re-assignment replaces the old one). */
    @Transactional
    public void assignTechnician(LoginUser user, int ticketId, Integer technicianId) {
        Ticket t = findTicket(ticketId);
        checkCanWork(user, t);
        if (technicianId == null) {
            throw new BadRequestException("Please select a technician.");
        }
        Technician tech = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new NotFoundException("Technician " + technicianId + " not found."));
        TicketStatus current = TicketStatus.valueOf(t.getStatus());

        if (current == TicketStatus.TECHNICIAN_ASSIGNED) {
            ticketRepository.assignTechnician(ticketId, technicianId, current.name());
            addHistory(ticketId, "TECHNICIAN_CHANGED", current.name(), current.name(),
                    "Technician changed to " + tech.getName(), user, true);
            return;
        }
        if (!current.canMoveTo(TicketStatus.TECHNICIAN_ASSIGNED)) {
            throw new InvalidStatusTransitionException(
                    "A technician can be assigned only after a support agent has taken the complaint (current status: "
                            + current + ").");
        }
        ticketRepository.assignTechnician(ticketId, technicianId, TicketStatus.TECHNICIAN_ASSIGNED.name());
        addHistory(ticketId, "TECHNICIAN_ASSIGNED", current.name(), TicketStatus.TECHNICIAN_ASSIGNED.name(),
                "Technician " + tech.getName() + " assigned", user, true);
    }

    // =====================================================================
    // STATUS, REMARKS, RESOLUTION
    // =====================================================================

    /**
     * Simple status change by agent or admin.
     * ASSIGNED / TECHNICIAN_ASSIGNED / RESOLVED have their own actions (pick/assign/resolve).
     */
    @Transactional
    public void changeStatus(LoginUser user, int ticketId, String statusText) {
        Ticket t = findTicket(ticketId);
        checkCanWork(user, t);
        TicketStatus next = parseStatus(statusText);

        Set<TicketStatus> allowed = user.getRole() == Role.ADMIN
                ? Set.of(TicketStatus.IN_PROGRESS, TicketStatus.CLOSED, TicketStatus.CANCELLED)
                : Set.of(TicketStatus.IN_PROGRESS, TicketStatus.CLOSED);
        if (!allowed.contains(next)) {
            throw new BadRequestException("Use the proper action to set status " + next
                    + ". Allowed here: " + allowed);
        }
        changeStatusInternal(t, next, "Status changed to " + next, user, "STATUS_CHANGED");
    }

    /** Internal troubleshooting remark (agent/admin) or technician work update. Never shown to customers. */
    @Transactional
    public void addInternalRemark(LoginUser user, int ticketId, String remarks) {
        Ticket t = findTicket(ticketId);
        checkCanWork(user, t);
        String text = Validator.required(remarks, "Remarks");
        String action = user.getRole() == Role.TECHNICIAN ? "WORK_UPDATE" : "INTERNAL_REMARK";
        addHistory(ticketId, action, t.getStatus(), t.getStatus(), text, user, false);
    }

    /**
     * Resolve a complaint with resolution remarks.
     * Agent/admin can resolve basic issues directly; technician resolves technical jobs.
     * customerVisible decides whether the customer can read the remarks.
     */
    @Transactional
    public void resolve(LoginUser user, int ticketId, String remarks, boolean customerVisible) {
        Ticket t = findTicket(ticketId);
        checkCanWork(user, t);
        String text = Validator.required(remarks, "Resolution remarks");
        if (user.getRole() == Role.TECHNICIAN && !TicketStatus.TECHNICIAN_ASSIGNED.name().equals(t.getStatus())) {
            throw new InvalidStatusTransitionException("Technician can resolve only TECHNICIAN_ASSIGNED jobs.");
        }
        TicketStatus current = TicketStatus.valueOf(t.getStatus());
        if (!current.canMoveTo(TicketStatus.RESOLVED)) {
            throw new InvalidStatusTransitionException("Cannot resolve a complaint that is " + current + ".");
        }
        ticketRepository.updateStatus(ticketId, TicketStatus.RESOLVED.name());
        addHistory(ticketId, "RESOLVED", current.name(), TicketStatus.RESOLVED.name(), text, user, customerVisible);
    }

    // =====================================================================
    // helpers
    // =====================================================================

    private void changeStatusInternal(Ticket t, TicketStatus next, String remarks, LoginUser user, String action) {
        TicketStatus current = TicketStatus.valueOf(t.getStatus());
        if (!current.canMoveTo(next)) {
            throw new InvalidStatusTransitionException(
                    "Status cannot change from " + current + " to " + next + ".");
        }
        ticketRepository.updateStatus(t.getTicketId(), next.name());
        addHistory(t.getTicketId(), action, current.name(), next.name(), remarks, user, true);
    }

    private void addHistory(int ticketId, String action, String oldStatus, String newStatus, String remarks,
            LoginUser user, boolean customerVisible) {
        historyRepository.save(new TicketHistory(ticketId, action, oldStatus, newStatus, remarks,
                user.getRole().name(), user.getId(), customerVisible));
    }

    private Ticket findTicket(int ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Complaint #" + ticketId + " not found."));
    }

    /** Who can VIEW a ticket. */
    private void checkCanView(LoginUser user, Ticket t) {
        boolean ok = switch (user.getRole()) {
            case ADMIN -> true;
            case CUSTOMER -> t.getCustomerId() == user.getId();
            // agents may also open unassigned complaints to decide whether to pick them
            case AGENT -> t.getAgentId() == null || t.getAgentId() == user.getId();
            case TECHNICIAN -> t.getTechnicianId() != null && t.getTechnicianId() == user.getId();
        };
        if (!ok) {
            throw new ForbiddenException("You are not allowed to view this complaint.");
        }
    }

    /** Who can WORK on (change) a ticket: admin, the assigned agent, or the assigned technician. */
    private void checkCanWork(LoginUser user, Ticket t) {
        boolean ok = switch (user.getRole()) {
            case ADMIN -> true;
            case AGENT -> t.getAgentId() != null && t.getAgentId() == user.getId();
            case TECHNICIAN -> t.getTechnicianId() != null && t.getTechnicianId() == user.getId();
            case CUSTOMER -> false;
        };
        if (!ok) {
            throw new ForbiddenException("This complaint is not assigned to you.");
        }
    }

    private DuplicateComplaintException duplicateError(Category category) {
        return new DuplicateComplaintException("You already have an active complaint in category '"
                + category.getCategoryName() + "'. Please wait until it is resolved or cancel it first.");
    }

    private Priority parsePriority(String text) {
        try {
            return Priority.valueOf(Validator.required(text, "Priority").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Priority must be LOW, MEDIUM or HIGH.");
        }
    }

    private TicketStatus parseStatus(String text) {
        try {
            return TicketStatus.valueOf(Validator.required(text, "Status").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown status: " + text);
        }
    }
}

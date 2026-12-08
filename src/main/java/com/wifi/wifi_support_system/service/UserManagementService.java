package com.wifi.wifi_support_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wifi.wifi_support_system.exception.BadRequestException;
import com.wifi.wifi_support_system.exception.NotFoundException;
import com.wifi.wifi_support_system.model.Agent;
import com.wifi.wifi_support_system.model.Customer;
import com.wifi.wifi_support_system.model.Technician;
import com.wifi.wifi_support_system.repository.AgentRepository;
import com.wifi.wifi_support_system.repository.CustomerRepository;
import com.wifi.wifi_support_system.repository.TechnicianRepository;

/** Admin module: manage customers, support agents and technicians. */
@Service
public class UserManagementService {

    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final TechnicianRepository technicianRepository;

    public UserManagementService(CustomerRepository customerRepository, AgentRepository agentRepository,
            TechnicianRepository technicianRepository) {
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.technicianRepository = technicianRepository;
    }

    // ===================== Customers =====================

    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public void updateCustomer(int id, Customer c) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer " + id + " not found."));
        c.setName(Validator.required(c.getName(), "Name"));
        c.setEmail(Validator.email(c.getEmail()));
        c.setPhone(Validator.phone(c.getPhone()));
        customerRepository.findByEmail(c.getEmail())
                .filter(other -> other.getCustomerId() != existing.getCustomerId())
                .ifPresent(other -> {
                    throw new BadRequestException("Email is already used by another customer.");
                });
        customerRepository.update(id, c);
        if (c.getPassword() != null && !c.getPassword().isBlank()) {
            customerRepository.updatePassword(id, Validator.password(c.getPassword()));
        }
    }

    public void deleteCustomer(int id) {
        if (customerRepository.delete(id) == 0) {
            throw new NotFoundException("Customer " + id + " not found.");
        }
    }

    // ===================== Agents =====================

    public List<Agent> getAgents() {
        return agentRepository.findAll();
    }

    public void addAgent(Agent a) {
        a.setName(Validator.required(a.getName(), "Name"));
        a.setEmail(Validator.email(a.getEmail()));
        a.setPhone(Validator.phone(a.getPhone()));
        a.setPassword(Validator.password(a.getPassword()));
        if (agentRepository.findByEmail(a.getEmail()).isPresent()) {
            throw new BadRequestException("An agent with this email already exists.");
        }
        agentRepository.save(a);
    }

    public void updateAgent(int id, Agent a) {
        agentRepository.findById(id).orElseThrow(() -> new NotFoundException("Agent " + id + " not found."));
        a.setName(Validator.required(a.getName(), "Name"));
        a.setEmail(Validator.email(a.getEmail()));
        a.setPhone(Validator.phone(a.getPhone()));
        agentRepository.findByEmail(a.getEmail())
                .filter(other -> other.getAgentId() != id)
                .ifPresent(other -> {
                    throw new BadRequestException("Email is already used by another agent.");
                });
        agentRepository.update(id, a);
        if (a.getPassword() != null && !a.getPassword().isBlank()) {
            agentRepository.updatePassword(id, Validator.password(a.getPassword()));
        }
    }

    public void deleteAgent(int id) {
        if (agentRepository.delete(id) == 0) {
            throw new NotFoundException("Agent " + id + " not found.");
        }
    }

    // ===================== Technicians =====================

    public List<Technician> getTechnicians() {
        return technicianRepository.findAll();
    }

    public void addTechnician(Technician t) {
        t.setName(Validator.required(t.getName(), "Name"));
        t.setEmail(Validator.email(t.getEmail()));
        t.setPhone(Validator.phone(t.getPhone()));
        t.setPassword(Validator.password(t.getPassword()));
        if (technicianRepository.findByEmail(t.getEmail()).isPresent()) {
            throw new BadRequestException("A technician with this email already exists.");
        }
        technicianRepository.save(t);
    }

    public void updateTechnician(int id, Technician t) {
        technicianRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Technician " + id + " not found."));
        t.setName(Validator.required(t.getName(), "Name"));
        t.setEmail(Validator.email(t.getEmail()));
        t.setPhone(Validator.phone(t.getPhone()));
        technicianRepository.findByEmail(t.getEmail())
                .filter(other -> other.getTechnicianId() != id)
                .ifPresent(other -> {
                    throw new BadRequestException("Email is already used by another technician.");
                });
        technicianRepository.update(id, t);
        if (t.getPassword() != null && !t.getPassword().isBlank()) {
            technicianRepository.updatePassword(id, Validator.password(t.getPassword()));
        }
    }

    public void deleteTechnician(int id) {
        if (technicianRepository.delete(id) == 0) {
            throw new NotFoundException("Technician " + id + " not found.");
        }
    }
}

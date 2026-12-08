package com.wifi.wifi_support_system.service;

import org.springframework.stereotype.Service;

import com.wifi.wifi_support_system.exception.BadRequestException;
import com.wifi.wifi_support_system.exception.UnauthorizedException;
import com.wifi.wifi_support_system.model.Customer;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Role;
import com.wifi.wifi_support_system.repository.AdminRepository;
import com.wifi.wifi_support_system.repository.AgentRepository;
import com.wifi.wifi_support_system.repository.CustomerRepository;
import com.wifi.wifi_support_system.repository.TechnicianRepository;

/**
 * Login and customer self-registration.
 * Note: as decided for this academic project, passwords are stored and compared as plain text.
 */
@Service
public class AuthService {

    private static final String WRONG_LOGIN = "Invalid login details.";

    private final AdminRepository adminRepository;
    private final CustomerRepository customerRepository;
    private final AgentRepository agentRepository;
    private final TechnicianRepository technicianRepository;

    // Constructor injection of four repository beans
    public AuthService(AdminRepository adminRepository, CustomerRepository customerRepository,
            AgentRepository agentRepository, TechnicianRepository technicianRepository) {
        this.adminRepository = adminRepository;
        this.customerRepository = customerRepository;
        this.agentRepository = agentRepository;
        this.technicianRepository = technicianRepository;
    }

    /** Checks the login details in the table that belongs to the selected role. */
    public LoginUser login(String roleText, String loginId, String password) {
        Role role = parseRole(roleText);
        String id = Validator.required(loginId, "Email / username");
        String pass = Validator.required(password, "Password");

        return switch (role) {
            case ADMIN -> adminRepository.findByUsername(id)
                    .filter(a -> a.getPassword().equals(pass))
                    .map(a -> new LoginUser(a.getAdminId(), Role.ADMIN, a.getUsername()))
                    .orElseThrow(() -> new UnauthorizedException(WRONG_LOGIN));
            case CUSTOMER -> customerRepository.findByEmail(id)
                    .filter(c -> c.getPassword().equals(pass))
                    .map(c -> new LoginUser(c.getCustomerId(), Role.CUSTOMER, c.getName()))
                    .orElseThrow(() -> new UnauthorizedException(WRONG_LOGIN));
            case AGENT -> agentRepository.findByEmail(id)
                    .filter(a -> a.getPassword().equals(pass))
                    .map(a -> new LoginUser(a.getAgentId(), Role.AGENT, a.getName()))
                    .orElseThrow(() -> new UnauthorizedException(WRONG_LOGIN));
            case TECHNICIAN -> technicianRepository.findByEmail(id)
                    .filter(t -> t.getPassword().equals(pass))
                    .map(t -> new LoginUser(t.getTechnicianId(), Role.TECHNICIAN, t.getName()))
                    .orElseThrow(() -> new UnauthorizedException(WRONG_LOGIN));
        };
    }

    /** Customer self-registration. */
    public void registerCustomer(Customer c) {
        c.setName(Validator.required(c.getName(), "Name"));
        c.setEmail(Validator.email(c.getEmail()));
        c.setPhone(Validator.phone(c.getPhone()));
        c.setPassword(Validator.password(c.getPassword()));
        if (customerRepository.findByEmail(c.getEmail()).isPresent()) {
            throw new BadRequestException("An account with this email already exists.");
        }
        customerRepository.save(c);
    }

    private Role parseRole(String roleText) {
        try {
            return Role.valueOf(Validator.required(roleText, "Role").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Unknown role: " + roleText);
        }
    }
}

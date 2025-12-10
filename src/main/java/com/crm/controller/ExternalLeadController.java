package com.crm.controller;

import com.crm.entity.Lead;
import com.crm.service.EmailService;
import com.crm.service.LeadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ExternalLeadController {

    private final LeadService leadService;
    private final EmailService emailService;

    @Value("${crm.manager.email:tharanyam06@gmail.com}")
    private String managerEmail;

    public ExternalLeadController(LeadService leadService, EmailService emailService) {
        this.leadService = leadService;
        this.emailService = emailService;
    }

    // Accept form POSTs (application/x-www-form-urlencoded) or JSON
    @CrossOrigin
    @PostMapping("/leads")
    public String createLead(@RequestParam(required = false) String name,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) String source,
                             @RequestParam(required = false) String message) {
        Lead lead = new Lead();
        lead.setName(name);
        lead.setEmail(email);
        lead.setSource(source == null ? "Website" : source);
        lead.setStatus("New");
        // Optionally store message in status or notes field of lead entity if present
        // If your Lead entity had a notes field, set it. If not, ignore.
        try {
            leadService.save(lead);
        } catch (Exception ex) {
            return "ERROR: " + ex.getMessage();
        }

        // Notify manager via email (will be skipped if mail not configured)
        if (email != null && !email.isBlank()) {
            String subject = "New Lead from Website";
            String text = "New lead submitted:\nName: " + name + "\nEmail: " + email + "\nSource: " + source + "\nMessage: " + message;
            emailService.sendSimpleEmail(managerEmail, subject, text);
        }

        return "OK";
    }
}

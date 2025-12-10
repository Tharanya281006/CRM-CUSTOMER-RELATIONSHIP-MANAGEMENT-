package com.crm.controller;

import com.crm.entity.Customer;
import com.crm.entity.Lead;
import com.crm.service.CustomerService;
import com.crm.service.EmailService;
import com.crm.service.LeadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
public class LeadController {

    private final LeadService leadService;
    private final CustomerService customerService;
    private final EmailService emailService;

    @Value("${crm.support.email:support@yourcompany.com}")
    private String supportEmail;

    public LeadController(LeadService leadService, CustomerService customerService, EmailService emailService) {
        this.leadService = leadService;
        this.customerService = customerService;
        this.emailService = emailService;
    }

    @GetMapping("/leads")
    public String listLeads(Model model) {
        model.addAttribute("leads", leadService.getAll());
        model.addAttribute("lead", new Lead());
        return "leads";
    }

    @PostMapping("/leads/save")
    public String saveLead(@ModelAttribute Lead lead) {
        // Clean up status - trim whitespace and set default if empty
        if (lead.getStatus() == null || lead.getStatus().trim().isEmpty()) {
            lead.setStatus("New");
        } else {
            lead.setStatus(lead.getStatus().trim());
        }
        
        // Debug logging
        System.out.println("💾 Saving lead: " + lead.getName() + " with status: [" + lead.getStatus() + "]");
        
        Lead savedLead = leadService.save(lead);
        
        System.out.println("✅ Lead saved with ID: " + savedLead.getId() + ", Status: [" + savedLead.getStatus() + "]");

        // Send promotional offer email to new lead
        if (savedLead.getEmail() != null && !savedLead.getEmail().isBlank()) {
            String subject = "Special Offer for Your Website Project, " + savedLead.getName() + "!";
            String currentDate = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
            String text = String.format("""
                Hi %s, 👋
                
                Thank you for reaching out to us on %s.
                
                We are excited to help you build your new website!
                To welcome you, we're offering **exclusive limited-time discounts**:
                
                🔥 **Website Development Offers**
                • Static Website — 20%% OFF
                • Dynamic Website — 25%% OFF
                • E-commerce Website — 30%% OFF
                • Full CRM + Website Combo — 40%% OFF
                
                💡 Why choose us?
                ✔ Fast delivery
                ✔ Responsive design
                ✔ SEO optimization
                ✔ Free hosting for 1 month
                ✔ Lifetime support options
                
                Here are some sample templates you can choose from:
                1. Business Landing Page
                2. Portfolio Website
                3. Furniture Shop Website
                4. CRM Dashboard UI
                5. E-commerce Product Catalog
                
                Click here to see templates:
                http://localhost:8080/templates
                
                If you want to proceed, just reply "YES" to this email
                or call us at: +91-XXXXXXXXXX
                
                Looking forward to working with you!
                
                Best regards,
                CRM Manager
                Website Development Team
                Contact: %s
                """, savedLead.getName(), currentDate, supportEmail);
            
            System.out.println("📧 Sending promotional offer email to: " + savedLead.getEmail());
            try {
                emailService.sendSimpleEmail(savedLead.getEmail(), subject, text);
                System.out.println("✅ Promotional email sent successfully!");
            } catch (Exception e) {
                System.err.println("❌ Failed to send promotional email: " + e.getMessage());
            }
        }

        return "redirect:/leads";
    }

    @GetMapping("/leads/convert/{id}")
    public String convertLead(@PathVariable Long id) {
        try {
            Lead lead = leadService.getById(id);
            Customer customer = new Customer();
            customer.setName(lead.getName());
            customer.setEmail(lead.getEmail());
            customer.setPhone(""); // Default
            customer.setCompany(""); // Default
            customer.setNotes("Converted from lead source: " + lead.getSource() + "\nConversion date: " + java.time.LocalDate.now());
            customerService.save(customer);
            
            leadService.delete(id);
            return "redirect:/customers";
        } catch (Exception e) {
            System.err.println("Error during lead conversion: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/leads?error=conversion-failed";
        }
    }

    @GetMapping("/leads/delete/{id}")
    public String deleteLead(@PathVariable Long id) {
        leadService.delete(id);
        return "redirect:/leads";
    }

    @PostMapping("/leads/deleteAll")
    public String deleteAllLeads() {
        leadService.getAll().forEach(lead -> leadService.delete(lead.getId()));
        return "redirect:/leads";
    }

    @PostMapping("/leads/updateStatus")
    public String updateLeadStatusForm(@RequestParam Long id, @RequestParam String status) {
        Lead lead = leadService.getById(id);
        if (lead != null) {
            lead.setStatus(status.trim());
            leadService.save(lead);
        }
        return "redirect:/leads";
    }

    @PostMapping("/leads/update-status/{id}")
    @ResponseBody
    public Map<String, Object> updateLeadStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            Lead lead = leadService.getById(id);
            String newStatus = payload.get("status");
            String notes = payload.get("notes");
            
            lead.setStatus(newStatus);
            if (notes != null) {
                // Append new notes with timestamp
                String existingNotes = lead.getNotes() != null ? lead.getNotes() + "\n\n" : "";
                lead.setNotes(existingNotes + java.time.LocalDateTime.now() + ": " + notes);
            }
            
            leadService.save(lead);

            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }

    @PostMapping("/leads/mark-outcome/{id}")
    @ResponseBody
    public Map<String, Object> markLeadOutcome(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        try {
            Lead lead = leadService.getById(id);
            String outcome = payload.get("outcome"); // "won" or "lost"
            String notes = payload.get("notes");

            lead.setOutcome(outcome);
            lead.setStatus("Closed");
            
            if (notes != null) {
                String existingNotes = lead.getNotes() != null ? lead.getNotes() + "\n\n" : "";
                lead.setNotes(existingNotes + java.time.LocalDateTime.now() + " - Deal " + outcome.toUpperCase() + ": " + notes);
            }
            
            leadService.save(lead);

            return Map.of("success", true);
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }
}
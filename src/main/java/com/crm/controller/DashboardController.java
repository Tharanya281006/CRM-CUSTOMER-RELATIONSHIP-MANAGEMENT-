package com.crm.controller;

import com.crm.service.CustomerService;
import com.crm.service.LeadService;
import com.crm.service.SaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class DashboardController {

    private final CustomerService customerService;
    private final LeadService leadService;
    private final SaleService saleService;

    public DashboardController(CustomerService customerService, LeadService leadService, SaleService saleService) {
        this.customerService = customerService;
        this.leadService = leadService;
        this.saleService = saleService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Get all data first to prevent multiple database calls
        List<com.crm.entity.Customer> customers = customerService.getAll();
        List<com.crm.entity.Lead> leads = leadService.getAll();
        List<com.crm.entity.Sale> sales = saleService.getAll();

        // Add totals
        model.addAttribute("totalCustomers", customers.size());
        model.addAttribute("totalLeads", leads.size());
        model.addAttribute("totalSales", sales.stream().mapToDouble(s -> s.getAmount()).sum());
        model.addAttribute("todayDate", LocalDate.now());

        // Add recent items, safely handling empty lists
        model.addAttribute("recentCustomers", customers.isEmpty() ? 
            new ArrayList<>() : customers.subList(0, Math.min(5, customers.size())));
        model.addAttribute("recentSales", sales.isEmpty() ? 
            new ArrayList<>() : sales.subList(0, Math.min(5, sales.size())));

        // Debug: Show all leads and their statuses
        System.out.println("\n📈 Dashboard - Total leads: " + leads.size());
        leads.forEach(l -> System.out.println("  - Lead: " + l.getName() + ", Status: [" + l.getStatus() + "] len=" + (l.getStatus() != null ? l.getStatus().length() : "null")));
        
        // Group leads by status, ensuring all pipeline stages exist
        Map<String, java.util.List<com.crm.entity.Lead>> leadsByStatus = leads.stream()
                .collect(Collectors.groupingBy(l -> l.getStatus() == null ? "New" : l.getStatus()));
        
        // Debug: Show grouping results
        System.out.println("\n📊 Leads grouped by status:");
        leadsByStatus.forEach((status, list) -> System.out.println("  - [" + status + "]: " + list.size() + " leads"));
        
        // Initialize empty lists for all stages if they don't exist
        Arrays.asList("New", "Contacted", "Qualified", "Proposal", "Negotiation", "Closed")
            .forEach(stage -> leadsByStatus.putIfAbsent(stage, new ArrayList<>()));
            
        model.addAttribute("leadsByStatus", leadsByStatus);
        // Provide ordered pipeline stages to the template (avoid using T(...) in Thymeleaf)
        List<String> pipelineStages = Arrays.asList("New", "Contacted", "Qualified", "Proposal", "Negotiation", "Closed");
        model.addAttribute("pipelineStages", pipelineStages);
        // Widgets order can be persisted client-side; provide default widget ids
        model.addAttribute("defaultWidgets", new String[]{"totals", "recentCustomers", "recentSales", "pipeline"});
        return "dashboard";
    }
}
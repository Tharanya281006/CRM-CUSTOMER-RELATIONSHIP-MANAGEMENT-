package com.crm.controller;

import com.crm.entity.Customer;
import com.crm.service.CustomerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class WelcomeController {

    private final CustomerService customerService;

    @Value("${crm.support.email:support@yourcompany.com}")
    private String supportEmail;

    public WelcomeController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/welcome/{customerId}")
    public String welcomePage(@PathVariable Long customerId, Model model) {
        Customer customer = customerService.getById(customerId);
        model.addAttribute("customer", customer);
        model.addAttribute("supportEmail", supportEmail);
        return "welcome";
    }
}
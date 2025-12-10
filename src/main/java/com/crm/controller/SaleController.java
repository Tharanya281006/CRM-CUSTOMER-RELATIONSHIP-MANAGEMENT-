package com.crm.controller;

import com.crm.entity.Sale;
import com.crm.service.CustomerService;
import com.crm.service.SaleService;
import com.opencsv.CSVWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
public class SaleController {

    private final SaleService saleService;
    private final CustomerService customerService;

    public SaleController(SaleService saleService, CustomerService customerService) {
        this.saleService = saleService;
        this.customerService = customerService;
    }

    @GetMapping("/sales")
    public String listSales(Model model) {
        model.addAttribute("sales", saleService.getAll());
        model.addAttribute("sale", new Sale());
        model.addAttribute("customers", customerService.getAll());
        return "sales";
    }

    @PostMapping("/sales/save")
    public String saveSale(@ModelAttribute Sale sale) {
        saleService.save(sale);
        return "redirect:/sales";
    }

    @GetMapping("/sales/delete/{id}")
    public String deleteSale(@PathVariable Long id) {
        saleService.delete(id);
        return "redirect:/sales";
    }

    @GetMapping("/sales/export")
    public void exportSalesCsv(HttpServletResponse response) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=sales.csv");

        List<Sale> sales = saleService.getAll();
        CSVWriter writer = new CSVWriter(response.getWriter());
        writer.writeNext(new String[]{"ID", "Customer ID", "Date", "Amount", "Status"});

        for (Sale sale : sales) {
            writer.writeNext(new String[]{
                    sale.getId().toString(),
                    sale.getCustomerId().toString(),
                    sale.getDate().toString(),
                    String.valueOf(sale.getAmount()),
                    sale.getStatus()
            });
        }
        writer.close();
    }
}
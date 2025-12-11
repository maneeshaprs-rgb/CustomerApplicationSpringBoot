package com.example.maneesha1.controller;


import com.example.maneesha1.model.Customer;
import com.example.maneesha1.model.Holiday;
import com.example.maneesha1.repository.CustomerRepository;
import com.example.maneesha1.repository.HolidayRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Controller
@RequestMapping
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerRepository repository;
    private final CustomerService service;
    private final HolidayRepository holidayRepo;
    private final HolidayService holidayService;

    @GetMapping("/")
    public String home() {
        return "redirect:/customers";
    }

    //show create form
    @GetMapping("/customers/new")
    public String createForm(Model model) {
        Customer customer = new Customer();
        model.addAttribute("customer", new Customer());
        return "customer-form";
    }

    //list +search + pagination + date filter
    @GetMapping("/customers")
    public String list(@RequestParam(name = "keyword", required = false) String keyword,
                       @RequestParam(name = "fromDate", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                       @RequestParam(name = "toDate", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        var pageCustomers = service.search(keyword, fromDate, toDate, page, size);
        model.addAttribute("pageCustomers", pageCustomers);
        model.addAttribute("customers", pageCustomers.getContent());
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);

        return "customers";
    }

    //create customer
    @PostMapping("/customers")
    public String create(@Valid @ModelAttribute("customer") Customer customer,
                         BindingResult br,
                         RedirectAttributes ra,
                         Model model) {
        // 1. If field validation fails → return form
        if (br.hasErrors()) {
            return "customer-form";
        }

        //duplicate check for manual customer ID
        if (repository.existsById(customer.getId())) {
            br.rejectValue("id", "error.id", "Customer with id " + customer.getId() + " already exists");
            return "customer-form";
        }
        service.save(customer);
        ra.addFlashAttribute("success", "Customer with id " + customer.getId() + " created successfully");
        return "redirect:/customers";

    }

    //show edit form
    @GetMapping("/customers/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("customer", service.get(id));
        return "customer-form";
    }

    //update customer
    @PostMapping("/customers/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("customer") Customer customer,
                         BindingResult br,
                         RedirectAttributes ra,
                         Model model) {
        // Validation errors → reload form
        if (br.hasErrors()) {
            customer.setId(id); // restore ID so form action stays correct
            model.addAttribute("customer", customer);
            return "customer-form";
        }

        // Duplicate ID check
        if (repository.existsById(customer.getId()) && !customer.getId().equals(id)) {
            br.rejectValue("id", "error.id", "Customer ID already exists");
            return "customer-form";
        }
        // Save update
        customer.setId(id);
        service.save(customer);

        ra.addFlashAttribute("success",
                "Customer with id " + customer.getId() + " updated successfully");

        return "redirect:/customers";
    }

    @PostMapping("/customers/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("warning", "Customer deleted.");
        return "redirect:/customers";
    }

    @GetMapping("/investment/{id}")
    public String investment(@PathVariable Long id, Model model) {
        Customer c = service.get(id);
        model.addAttribute("customer", c);
        model.addAttribute("rows", service.calculateInvestment(c));
        return "customer-investment";
    }

    @GetMapping("/holiday/{id}")
    public String holidayForm(@PathVariable Long id, Model model) {
        Customer c = service.get(id);

        Holiday h = new Holiday();
        h.setCustomer(c);//link to customer

        model.addAttribute("holiday", h);
        model.addAttribute("customer", c);
        //model.addAttribute("holidays", holidayRepo.findByCustomerId(id));//this "holidays use by customer-holiday"

        // Existing holidays
        var holidays = holidayService.getHolidaysForCustomer(id);
        model.addAttribute("holidays", holidays);

        model.addAttribute("totalHolidays", holidays.size());
        return  "customer-holiday";
    }

    @PostMapping("/holiday/{id}")
    public String submitHoliday(@PathVariable Long id,
                                @Valid @ModelAttribute("holiday") Holiday holiday,
                                BindingResult br,
                                RedirectAttributes ra,
                                Model model){

        if (br.hasErrors()) {
            model.addAttribute("customer", holiday.getCustomer());
            return "customer-holiday";
        }

        holidayService.save(holiday);
        //post holiday
        //model.addAttribute("totalHolidays",holidayService.countHolidaysForCustomer(customerId));
        ra.addFlashAttribute("success",
                "Holiday request submitted for Customer ID " + holiday.getCustomer().getId());

        return "redirect:/customers";
    }


}

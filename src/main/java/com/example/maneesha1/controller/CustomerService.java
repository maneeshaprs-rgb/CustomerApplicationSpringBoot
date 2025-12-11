package com.example.maneesha1.controller;

import com.example.maneesha1.model.Customer;
import com.example.maneesha1.model.InvestmentRow;
import com.example.maneesha1.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repo;
    public Page<Customer> search(String keyword,
                                 LocalDate fromDate,
                                 LocalDate toDate,
                                 int page,
                                 int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());

        // 1️ DATE FILTER has highest priority
        if (fromDate != null || toDate != null) {

            if (fromDate == null) {
                fromDate = LocalDate.of(1900, 1, 1);
            }
            if (toDate == null) {
                toDate = LocalDate.of(3000, 1, 1);
            }

            return repo.findBySavingDateBetween(fromDate, toDate, pageable);
        }

        // 2️ If no keyword → return all
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll(pageable);
        }

        String trimmed = keyword.trim();

        // 3️ Search by ID
        try {
            Long id = Long.parseLong(trimmed);

            return repo.findById(id)
                    .map(c -> new PageImpl<>(List.of(c), pageable, 1))
                    .orElseGet(() -> new PageImpl<>(List.of(), pageable, 0));
        } catch (NumberFormatException ignore) {}

        // 4️ Search by price
        try {
            Double price = Double.parseDouble(trimmed);
            Page<Customer> byPrice = repo.findByInitialDeposit(price, pageable);
            if (!byPrice.isEmpty()) return byPrice;
        } catch (NumberFormatException ignore) {}

        // 5️ Search by name
        return repo.findByNameContainingIgnoreCase(trimmed, pageable);
    }


    /*
    public Page<Customer> search(String keyword,
                                 LocalDate fromDate,
                                 LocalDate toDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by("id").ascending());
        //if no keyword show all
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll(pageable);
        }


        // If fromDate or toDate is provided → use date filter
        // 1️ DATE FILTER has highest priority
        if (fromDate != null || toDate != null) {

            if (fromDate == null) {
                fromDate = LocalDate.of(1900, 1, 1);
            }
            if (toDate == null) {
                toDate = LocalDate.of(3000, 1, 1);
            }

            return repo.findBySavingDateBetween(fromDate, toDate, pageable);
        }

        //method 1
        // If keyword is numeric, try ID match first if not search by name

//        try {
//            Long id = Long.parseLong(keyword.trim());
//            Optional<Customer> one = repo.findById(id);
//            return one.map(s -> new PageImpl<>(List.of(s), pageable, 1))
//                    .orElseGet(() -> new PageImpl<>(List.of(), pageable,
//                            0));
//        } catch (NumberFormatException ignore) {
//            return repo.findByNameContainingIgnoreCase(keyword.trim(),
//                    pageable);
//        }

        //method 2
        //adding search by price also with seperate try catch block
        String trimmed = keyword.trim();

        // Try ID search (integer)
        try {
            Long id = Long.parseLong(trimmed);

            return repo.findById(id)
                    .map(c -> new PageImpl<>(List.of(c), pageable, 1))
                    .orElseGet(() -> new PageImpl<>(List.of(), pageable, 0));
        }
        catch (NumberFormatException ignore) {
            // Not an integer → continue and try price
        }

        // Try price search (decimal)
        try {
            Double price = Double.parseDouble(trimmed);

            Page<Customer> priceMatches = repo.findByInitialDeposit(price, pageable);

            if (!priceMatches.isEmpty()) {
                return priceMatches;
            }
        }
        catch (NumberFormatException ignore) {
            // Not a double either → continue to name search
        }

        // Fallback → search by name
        return repo.findByNameContainingIgnoreCase(trimmed, pageable);
    }*/
    public Customer get(Long id) { return repo.findById(id).orElseThrow(); }
    public Customer save(Customer s) { return repo.save(s); }
    public void delete(Long id) { repo.deleteById(id); }

    public List<InvestmentRow> calculateInvestment(Customer c) {

        double rate = 0.0;

        // determine interest rate based on savingType
        if (c.getSavingType().equalsIgnoreCase("Saving-Regular")) {
            rate = 0.10; // 10%
        } else if (c.getSavingType().equalsIgnoreCase("Saving-Deluxe")) {
            rate = 0.15; // 15%
        }

        List<InvestmentRow> rows = new ArrayList<>();

        double start = c.getInitialDeposit();

        for (int year = 1; year <= c.getNoOfYears(); year++) {
            double interest = start * rate;
            double endBalance = start + interest;

            rows.add(new InvestmentRow(year, start, interest, endBalance));

            start = endBalance; // next year starts from endBalance
        }

        return rows;
    }


}
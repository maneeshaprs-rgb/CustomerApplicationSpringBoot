package com.example.maneesha1.controller;

import com.example.maneesha1.model.Holiday;
import com.example.maneesha1.repository.HolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HolidayService {
    private final HolidayRepository holidayRepo;

    public Holiday save(Holiday h) {
        return holidayRepo.save(h);
    }

    public int countHolidaysForCustomer(Long customerId) {
        return holidayRepo.findByCustomerIdOrderByStartDateDesc(customerId).size();
    }

    public List<Holiday> getHolidaysForCustomer(Long customerId) {
        return holidayRepo.findByCustomerIdOrderByStartDateDesc(customerId);
    }

}

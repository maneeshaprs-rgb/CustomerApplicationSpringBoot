package com.example.maneesha1.repository;

import com.example.maneesha1.model.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface HolidayRepository extends JpaRepository<Holiday,Long> {

    List<Holiday> findByCustomerId(Long customerId);

    List<Holiday> findByCustomerIdOrderByStartDateDesc(Long customerId);


}


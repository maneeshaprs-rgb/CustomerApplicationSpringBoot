package com.example.maneesha1.repository;

import com.example.maneesha1.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("SELECT COUNT(r) > 0 FROM Customer r where r.name =:name AND r.id = :id")
    boolean existsOverlappingBooking(@Param("name") String name, @Param("id") Long id);//not using anywhere

    //this support search by name
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);
    //this support search by initial deposit
    Page<Customer> findByInitialDeposit(Double deposit, Pageable pageable);
    // search by savingDate between two dates
    Page<Customer> findBySavingDateBetween(LocalDate from, LocalDate to, Pageable pageable);
}

package com.example.maneesha1.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Customer {
    @Id
    @NotNull(message = "Customer number is required")
    @Min(value = 1, message = "Customer number must be positive")
    private Long id;
    @NotBlank(message = "Name is required")
    private String name;
    @NotNull(message = "Initial deposit is required")
    @Positive(message = "Initial deposit must be greater than 0")
    private Double initialDeposit;
    @NotNull(message = "Number of years is required")
    @Positive(message = "Number of years must be greater than 0")
    private Integer noOfYears;
    @NotBlank(message = "Saving type is required")
    private String savingType;
    @NotNull(message = "Saving date is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")   // important for form binding
    private LocalDate savingDate;


}

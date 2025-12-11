package com.example.maneesha1;

import com.example.maneesha1.controller.CustomerController;
import com.example.maneesha1.controller.CustomerService;
import com.example.maneesha1.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@SpringBootTest
@AutoConfigureMockMvc
public class CustomerControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerController controller;

    private CustomerService mockService;


    @BeforeEach
    void setup() {
        mockService = Mockito.mock(CustomerService.class);
        ReflectionTestUtils.setField(controller, "service", mockService);
    }

    @Test
    void testHomeRedirectsToCustomers() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));
    }

    @Test
    void testListDisplaysCustomers() throws Exception {
        // Fake page of customers
        Page<Customer> fakePage = new PageImpl<>(List.of(
                new Customer(1L, "Alice", 1000.00, 2, "Saving-Regular", LocalDate.parse("2025-03-12"))
        ));

        when(mockService.search(null, LocalDate.parse("2025-03-12"),LocalDate.parse("2025-04-12"),0, 10)).thenReturn(fakePage);

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers"))     // view customers.html
                .andExpect(model().attributeExists("customers"))//Thymeleaf will receive a list of customers from model
                .andExpect(model().attributeExists("keyword"))
                .andExpect(model().attribute("currentPage", 0))
                .andExpect(model().attribute("pageSize", 10));

        verify(mockService).search(null, LocalDate.parse("2025-03-12"),LocalDate.parse("2025-04-12"),0, 10);
    }
    //  SHOW CREATE FORM
    @Test
    void testShowCreateForm() throws Exception {
        mockMvc.perform(get("/customers/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-form"))
                .andExpect(model().attributeExists("customer")); // form needs empty customer
    }
    //  CREATE CUSTOMER - SUCCESS

    @Test
    void testCreateCustomerSuccess() throws Exception {
        mockMvc.perform(post("/customers")
                        .param("id", "16")
                        .param("name", "John Doe")
                        .param("initialDeposit", "5000")
                        .param("noOfYears", "5")
                        .param("savingType", "Saving-Regular")
                        .param("savingDate", "2025-05-16"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));

        verify(mockService).save(Mockito.any(Customer.class));  // saved object
    }
    //  CREATE CUSTOMER - VALIDATION ERROR (missing name)
    @Test
    void testCreateCustomerValidationErrorMissingName() throws Exception {
        mockMvc.perform(post("/customers")
                        .param("id", "16")
                        .param("name", "") // invalid NotBlank
                        .param("initialDeposit", "5000")
                        .param("noOfYears", "5")
                        .param("savingType", "Saving-Regular")
                        .param("savingDate", "2025-05-16"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-form"));
        verify(mockService, Mockito.never()).save(Mockito.any());
    }
    //  SHOW EDIT FORM
    @Test
    void testShowEditForm() throws Exception {
        Customer c = new Customer(1L, "Jane", 9000.00, 3, "Saving-Regular",LocalDate.parse("2025-03-12"));
        when(mockService.get(1L)).thenReturn(c);

        mockMvc.perform(get("/customers/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-form"))
                .andExpect(model().attribute("customer", c));

        verify(mockService).get(1L);
    }
    //  UPDATE CUSTOMER - SUCCESS
    @Test
    void testUpdateCustomerSuccess() throws Exception {
        mockMvc.perform(post("/customers/1")
                        .param("name", "Jane Updated")
                        .param("initialDeposit", "7000")
                        .param("noOfYears", "6")
                        .param("savingType", "Saving-Regular")
                        .param("savingDate", "2025-05-16"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));

        verify(mockService).save(Mockito.any(Customer.class));
    }

    //  UPDATE CUSTOMER - VALIDATION ERROR
    @Test
    void testUpdateCustomerValidationError() throws Exception {
        mockMvc.perform(post("/customers/1")
                        .param("name", "") // invalid
                        .param("initialDeposit", "8000")
                        .param("noOfYears", "3")
                        .param("savingType", "Saving-Regular")
                        .param("savingDate", "2025-05-16"))
                .andExpect(status().isOk())
                .andExpect(view().name("customer-form"));

        verify(mockService, Mockito.never()).save(Mockito.any());
    }

    //  DELETE CUSTOMER
    @Test
    void testDeleteCustomer() throws Exception {
        mockMvc.perform(post("/customers/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/customers"));
        verify(mockService).delete(1L);
    }

    //  SEARCH CUSTOMER
    @Test
    void testSearchCustomers() throws Exception {
        Page<Customer> fakePage = new PageImpl<>(List.of(
                new Customer(2L, "Mark", 7500.00, 4, "Saving-Regular",LocalDate.parse("2025-03-12"))
        ));

        when(mockService.search(Mockito.eq("Mark"),Mockito.isNull(),Mockito.isNull(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(fakePage);

        mockMvc.perform(get("/customers").param("keyword", "Mark"))
                .andExpect(status().isOk())
                .andExpect(view().name("customers"))
                .andExpect(model().attributeExists("customers"))
                .andExpect(model().attribute("keyword", "Mark"));

        verify(mockService).search(Mockito.eq("Mark"), Mockito.isNull(),Mockito.isNull(),Mockito.anyInt(), Mockito.anyInt());
    }

}

package com.freschesolutions.custordmng.controller.customer;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;

import com.freschesolutions.custordmng.service.customer.CustomerService;

/**
 * HTTP-behavior tests for CustomerController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("DELETE /customers/{customerCode} -> 204 and forwards to deleteCustomer")
    void deleteCustomer_happyPath() throws Exception {
        mockMvc.perform(delete("/api/v1/customer/customers/{customerCode}", "1"))
                .andExpect(status().is(204));

        Mockito.verify(service).deleteCustomer(any());
    }

    @Test
    @DisplayName("DELETE /customers/{customerCode} with 'customerCode' longer than 11 -> 400")
    void deleteCustomer_customerCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(delete("/api/v1/customer/customers/{customerCode}", "x".repeat(11 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).deleteCustomer(any());
    }

    @Test
    @DisplayName("DELETE /customers/{customerCode} -> 5xx when the service throws")
    void deleteCustomer_serviceError_returnsServerError() throws Exception {
        Mockito.doThrow(new RuntimeException("Unexpected error"))
                .when(service)
                .deleteCustomer(any());

        mockMvc.perform(delete("/api/v1/customer/customers/{customerCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /customers/{customerCode} -> 200 and forwards to getCustomer")
    void getCustomer_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customer/customers/{customerCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getCustomer(any());
    }

    @Test
    @DisplayName("GET /customers/{customerCode} with 'customerCode' longer than 11 -> 400")
    void getCustomer_customerCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customer/customers/{customerCode}", "x".repeat(11 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getCustomer(any());
    }

    @Test
    @DisplayName("GET /customers/{customerCode} -> 5xx when the service throws")
    void getCustomer_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getCustomer(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customer/customers/{customerCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /customers -> 200 and forwards to listCustomers")
    void listCustomers_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customer/customers"))
                .andExpect(status().is(200));

        Mockito.verify(service).listCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customers with 'page' below its minimum (0) -> 400")
    void listCustomers_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customer/customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customers with 'size' below its minimum (1) -> 400")
    void listCustomers_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customer/customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customers with 'searchFilter' longer than 11 -> 400")
    void listCustomers_searchFilterTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("searchFilter", "x".repeat(11 + 1));

        mockMvc.perform(get("/api/v1/customer/customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customers -> 5xx when the service throws")
    void listCustomers_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listCustomers(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customer/customers"))
                .andExpect(status().is5xxServerError());
    }
}

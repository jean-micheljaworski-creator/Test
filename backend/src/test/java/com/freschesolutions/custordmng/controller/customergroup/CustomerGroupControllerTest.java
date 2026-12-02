package com.freschesolutions.custordmng.controller.customergroup;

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

import com.freschesolutions.custordmng.service.customergroup.CustomerGroupService;

/**
 * HTTP-behavior tests for CustomerGroupController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(CustomerGroupController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerGroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerGroupService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} -> 200 and forwards to getCustomerGroup")
    void getCustomerGroup_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customergroup/customer-groups/{customerGroupCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getCustomerGroup(any());
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} with 'customerGroupCode' longer than 2 -> 400")
    void getCustomerGroup_customerGroupCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customergroup/customer-groups/{customerGroupCode}", "x".repeat(2 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getCustomerGroup(any());
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} -> 5xx when the service throws")
    void getCustomerGroup_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getCustomerGroup(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customergroup/customer-groups/{customerGroupCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /customer-groups -> 200 and forwards to listCustomerGroups")
    void listCustomerGroups_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customergroup/customer-groups"))
                .andExpect(status().is(200));

        Mockito.verify(service).listCustomerGroups(any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups with 'page' below its minimum (0) -> 400")
    void listCustomerGroups_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customergroup/customer-groups").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomerGroups(any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups with 'size' below its minimum (1) -> 400")
    void listCustomerGroups_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customergroup/customer-groups").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomerGroups(any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups -> 5xx when the service throws")
    void listCustomerGroups_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listCustomerGroups(any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customergroup/customer-groups"))
                .andExpect(status().is5xxServerError());
    }
}

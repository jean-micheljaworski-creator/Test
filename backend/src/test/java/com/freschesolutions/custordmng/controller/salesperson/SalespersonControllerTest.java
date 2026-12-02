package com.freschesolutions.custordmng.controller.salesperson;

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

import com.freschesolutions.custordmng.service.salesperson.SalespersonService;

/**
 * HTTP-behavior tests for SalespersonController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(SalespersonController.class)
@AutoConfigureMockMvc(addFilters = false)
class SalespersonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SalespersonService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("GET /salespersons/{personId} -> 200 and forwards to getSalesperson")
    void getSalesperson_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/salesperson/salespersons/{personId}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getSalesperson(any());
    }

    @Test
    @DisplayName("GET /salespersons/{personId} with 'personId' longer than 3 -> 400")
    void getSalesperson_personIdTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/salesperson/salespersons/{personId}", "x".repeat(3 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getSalesperson(any());
    }

    @Test
    @DisplayName("GET /salespersons/{personId} -> 5xx when the service throws")
    void getSalesperson_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getSalesperson(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/salesperson/salespersons/{personId}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /salespersons -> 200 and forwards to listSalespersons")
    void listSalespersons_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/salesperson/salespersons"))
                .andExpect(status().is(200));

        Mockito.verify(service).listSalespersons(any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons with 'page' below its minimum (0) -> 400")
    void listSalespersons_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/salesperson/salespersons").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listSalespersons(any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons with 'size' below its minimum (1) -> 400")
    void listSalespersons_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/salesperson/salespersons").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listSalespersons(any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons -> 5xx when the service throws")
    void listSalespersons_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listSalespersons(any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/salesperson/salespersons"))
                .andExpect(status().is5xxServerError());
    }
}

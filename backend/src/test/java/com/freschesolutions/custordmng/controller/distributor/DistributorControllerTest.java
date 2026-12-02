package com.freschesolutions.custordmng.controller.distributor;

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

import com.freschesolutions.custordmng.service.distributor.DistributorService;

/**
 * HTTP-behavior tests for DistributorController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(DistributorController.class)
@AutoConfigureMockMvc(addFilters = false)
class DistributorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DistributorService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} -> 200 and forwards to getDistributor")
    void getDistributor_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/distributor/distributors/{distributionCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getDistributor(any());
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} with 'distributionCode' longer than 2 -> 400")
    void getDistributor_distributionCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/distributor/distributors/{distributionCode}", "x".repeat(2 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getDistributor(any());
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} -> 5xx when the service throws")
    void getDistributor_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getDistributor(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/distributor/distributors/{distributionCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /distributors -> 200 and forwards to listDistributors")
    void listDistributors_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/distributor/distributors"))
                .andExpect(status().is(200));

        Mockito.verify(service).listDistributors(any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors with 'page' below its minimum (0) -> 400")
    void listDistributors_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/distributor/distributors").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listDistributors(any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors with 'size' below its minimum (1) -> 400")
    void listDistributors_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/distributor/distributors").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listDistributors(any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors -> 5xx when the service throws")
    void listDistributors_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listDistributors(any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/distributor/distributors"))
                .andExpect(status().is5xxServerError());
    }
}

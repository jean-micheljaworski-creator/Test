package com.freschesolutions.custordmng.controller.contractorder;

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

import com.freschesolutions.custordmng.service.contractorder.ContractOrderService;

/**
 * HTTP-behavior tests for ContractOrderController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(ContractOrderController.class)
@AutoConfigureMockMvc(addFilters = false)
class ContractOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContractOrderService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("DELETE /contract-orders/{contractNumber} -> 204 and forwards to deleteContractOrder")
    void deleteContractOrder_happyPath() throws Exception {
        mockMvc.perform(delete("/api/v1/contractorder/contract-orders/{contractNumber}", "1"))
                .andExpect(status().is(204));

        Mockito.verify(service).deleteContractOrder(any());
    }

    @Test
    @DisplayName("DELETE /contract-orders/{contractNumber} with 'contractNumber' below its minimum (1) -> 400")
    void deleteContractOrder_contractNumberBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(delete("/api/v1/contractorder/contract-orders/{contractNumber}", belowMinimum("1")).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).deleteContractOrder(any());
    }

    @Test
    @DisplayName("DELETE /contract-orders/{contractNumber} -> 5xx when the service throws")
    void deleteContractOrder_serviceError_returnsServerError() throws Exception {
        Mockito.doThrow(new RuntimeException("Unexpected error"))
                .when(service)
                .deleteContractOrder(any());

        mockMvc.perform(delete("/api/v1/contractorder/contract-orders/{contractNumber}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /contract-orders/{contractNumber} -> 200 and forwards to getContractOrder")
    void getContractOrder_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/contractorder/contract-orders/{contractNumber}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getContractOrder(any());
    }

    @Test
    @DisplayName("GET /contract-orders/{contractNumber} with 'contractNumber' below its minimum (1) -> 400")
    void getContractOrder_contractNumberBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/contractorder/contract-orders/{contractNumber}", belowMinimum("1")).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getContractOrder(any());
    }

    @Test
    @DisplayName("GET /contract-orders/{contractNumber} -> 5xx when the service throws")
    void getContractOrder_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getContractOrder(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders/{contractNumber}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /contract-orders -> 200 and forwards to listContractOrders")
    void listContractOrders_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/contractorder/contract-orders")
                        .param("debtorCode", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).listContractOrders(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /contract-orders without required 'debtorCode' -> 400")
    void listContractOrders_missingdebtorCode_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/contractorder/contract-orders"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /contract-orders with 'page' below its minimum (0) -> 400")
    void listContractOrders_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("debtorCode", "1");
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listContractOrders(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /contract-orders with 'size' below its minimum (1) -> 400")
    void listContractOrders_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("debtorCode", "1");
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listContractOrders(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /contract-orders with 'debtorCode' longer than 11 -> 400")
    void listContractOrders_debtorCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("debtorCode", "1");
        params.set("debtorCode", "x".repeat(11 + 1));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listContractOrders(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /contract-orders with 'contractNumberSearch' below its minimum (1) -> 400")
    void listContractOrders_contractNumberSearchBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("debtorCode", "1");
        params.set("contractNumberSearch", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listContractOrders(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /contract-orders -> 5xx when the service throws")
    void listContractOrders_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listContractOrders(any(), any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/contractorder/contract-orders")
                        .param("debtorCode", "1"))
                .andExpect(status().is5xxServerError());
    }
}

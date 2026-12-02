package com.freschesolutions.custordmng.controller.customerdetail;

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

import com.freschesolutions.custordmng.service.customerdetail.CustomerDetailService;

/**
 * HTTP-behavior tests for CustomerDetailController, generated from the OpenAPI contract.
 * Do not edit manually - routes, parameters, constraints and status codes come from the contract.
 */
@WebMvcTest(CustomerDetailController.class)
@AutoConfigureMockMvc(addFilters = false)
class CustomerDetailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerDetailService service;

    @BeforeEach
    void resetMocks() {
        Mockito.reset(service);
    }

    /** A value just below a contract {@code minimum}, as the client would send it. */
    private static String belowMinimum(String minimum) {
        return new BigDecimal(minimum).subtract(BigDecimal.ONE).toPlainString();
    }

    @Test
    @DisplayName("GET /customers/{customerCode} -> 200 and forwards to getCustomer")
    void getCustomer_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/customers/{customerCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getCustomer(any());
    }

    @Test
    @DisplayName("GET /customers/{customerCode} with 'customerCode' longer than 11 -> 400")
    void getCustomer_customerCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customerdetail/customers/{customerCode}", "x".repeat(11 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getCustomer(any());
    }

    @Test
    @DisplayName("GET /customers/{customerCode} -> 5xx when the service throws")
    void getCustomer_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getCustomer(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/customers/{customerCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} -> 200 and forwards to getCustomerGroup")
    void getCustomerGroup_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/customer-groups/{customerGroupCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getCustomerGroup(any());
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} with 'customerGroupCode' longer than 2 -> 400")
    void getCustomerGroup_customerGroupCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups/{customerGroupCode}", "x".repeat(2 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getCustomerGroup(any());
    }

    @Test
    @DisplayName("GET /customer-groups/{customerGroupCode} -> 5xx when the service throws")
    void getCustomerGroup_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getCustomerGroup(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups/{customerGroupCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} -> 200 and forwards to getDistributor")
    void getDistributor_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/distributors/{distributionCode}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getDistributor(any());
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} with 'distributionCode' longer than 2 -> 400")
    void getDistributor_distributionCodeTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customerdetail/distributors/{distributionCode}", "x".repeat(2 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getDistributor(any());
    }

    @Test
    @DisplayName("GET /distributors/{distributionCode} -> 5xx when the service throws")
    void getDistributor_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getDistributor(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/distributors/{distributionCode}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /prospect-customers/{customerNumber} -> 200 and forwards to getProspectCustomer")
    void getProspectCustomer_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers/{customerNumber}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getProspectCustomer(any());
    }

    @Test
    @DisplayName("GET /prospect-customers/{customerNumber} with 'customerNumber' below its minimum (1) -> 400")
    void getProspectCustomer_customerNumberBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers/{customerNumber}", belowMinimum("1")).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getProspectCustomer(any());
    }

    @Test
    @DisplayName("GET /prospect-customers/{customerNumber} -> 5xx when the service throws")
    void getProspectCustomer_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getProspectCustomer(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers/{customerNumber}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /salespersons/{personId} -> 200 and forwards to getSalesperson")
    void getSalesperson_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/salespersons/{personId}", "1"))
                .andExpect(status().is(200));

        Mockito.verify(service).getSalesperson(any());
    }

    @Test
    @DisplayName("GET /salespersons/{personId} with 'personId' longer than 3 -> 400")
    void getSalesperson_personIdTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        mockMvc.perform(get("/api/v1/customerdetail/salespersons/{personId}", "x".repeat(3 + 1)).params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).getSalesperson(any());
    }

    @Test
    @DisplayName("GET /salespersons/{personId} -> 5xx when the service throws")
    void getSalesperson_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.getSalesperson(any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/salespersons/{personId}", "1"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /customer-groups -> 200 and forwards to listCustomerGroups")
    void listCustomerGroups_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/customer-groups"))
                .andExpect(status().is(200));

        Mockito.verify(service).listCustomerGroups(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups with 'page' below its minimum (0) -> 400")
    void listCustomerGroups_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomerGroups(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups with 'size' below its minimum (1) -> 400")
    void listCustomerGroups_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomerGroups(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups with 'searchFilter' longer than 40 -> 400")
    void listCustomerGroups_searchFilterTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("searchFilter", "x".repeat(40 + 1));

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listCustomerGroups(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /customer-groups -> 5xx when the service throws")
    void listCustomerGroups_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listCustomerGroups(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/customer-groups"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /distributors -> 200 and forwards to listDistributors")
    void listDistributors_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/distributors"))
                .andExpect(status().is(200));

        Mockito.verify(service).listDistributors(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors with 'page' below its minimum (0) -> 400")
    void listDistributors_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customerdetail/distributors").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listDistributors(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors with 'size' below its minimum (1) -> 400")
    void listDistributors_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customerdetail/distributors").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listDistributors(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors with 'searchFilter' longer than 34 -> 400")
    void listDistributors_searchFilterTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("searchFilter", "x".repeat(34 + 1));

        mockMvc.perform(get("/api/v1/customerdetail/distributors").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listDistributors(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /distributors -> 5xx when the service throws")
    void listDistributors_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listDistributors(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/distributors"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /prospect-customers -> 200 and forwards to listProspectCustomers")
    void listProspectCustomers_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers"))
                .andExpect(status().is(200));

        Mockito.verify(service).listProspectCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /prospect-customers with 'page' below its minimum (0) -> 400")
    void listProspectCustomers_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listProspectCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /prospect-customers with 'size' below its minimum (1) -> 400")
    void listProspectCustomers_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listProspectCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /prospect-customers with 'searchFilter' longer than 34 -> 400")
    void listProspectCustomers_searchFilterTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("searchFilter", "x".repeat(34 + 1));

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listProspectCustomers(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /prospect-customers -> 5xx when the service throws")
    void listProspectCustomers_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listProspectCustomers(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/prospect-customers"))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @DisplayName("GET /salespersons -> 200 and forwards to listSalespersons")
    void listSalespersons_happyPath() throws Exception {
        mockMvc.perform(get("/api/v1/customerdetail/salespersons"))
                .andExpect(status().is(200));

        Mockito.verify(service).listSalespersons(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons with 'page' below its minimum (0) -> 400")
    void listSalespersons_pageBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("page", belowMinimum("0"));

        mockMvc.perform(get("/api/v1/customerdetail/salespersons").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listSalespersons(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons with 'size' below its minimum (1) -> 400")
    void listSalespersons_sizeBelowMinimum_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("size", belowMinimum("1"));

        mockMvc.perform(get("/api/v1/customerdetail/salespersons").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listSalespersons(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons with 'searchFilter' longer than 34 -> 400")
    void listSalespersons_searchFilterTooLong_returnsBadRequest() throws Exception {
        LinkedMultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.set("searchFilter", "x".repeat(34 + 1));

        mockMvc.perform(get("/api/v1/customerdetail/salespersons").params(params))
                .andExpect(status().isBadRequest());

        Mockito.verify(service, Mockito.never()).listSalespersons(any(), any(), any(), any());
    }

    @Test
    @DisplayName("GET /salespersons -> 5xx when the service throws")
    void listSalespersons_serviceError_returnsServerError() throws Exception {
        Mockito.when(service.listSalespersons(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get("/api/v1/customerdetail/salespersons"))
                .andExpect(status().is5xxServerError());
    }
}

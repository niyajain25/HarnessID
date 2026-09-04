package com.harness.HarnessId.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harness.HarnessId.dto.WorkloadTokenEnrichRequest;
import com.harness.HarnessId.dto.WorkloadTokenRegisterRequest;
import com.harness.HarnessId.dto.WorkloadTokenResponse;
import com.harness.HarnessId.service.WorkloadTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkloadTokenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WorkloadTokenService workloadTokenService;

    @Test
    void registerApiReturnsJti() throws Exception {
        WorkloadTokenRegisterRequest request = new WorkloadTokenRegisterRequest();
        request.setSubject("ci-step");
        request.setAudience("https://sts.amazonaws.com");

        mockMvc.perform(post("/api/v1/workload-tokens/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.jti").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").isNumber())
                .andExpect(jsonPath("$.expiresAt").isNumber());
    }

    @Test
    void enrichApiReturnsNewJti() throws Exception {
        WorkloadTokenRegisterRequest registerRequest = new WorkloadTokenRegisterRequest();
        registerRequest.setSubject("ci-step");
        WorkloadTokenResponse registered = workloadTokenService.register(registerRequest);

        WorkloadTokenEnrichRequest enrichRequest = new WorkloadTokenEnrichRequest();
        enrichRequest.setToken(registered.getToken());
        enrichRequest.setClaims(Map.of("pipelineId", "pipe_1"));

        MvcResult result = mockMvc.perform(post("/api/v1/workload-tokens/enrich")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(enrichRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.jti").isNotEmpty())
                .andExpect(jsonPath("$.jti", not(registered.getJti())))
                .andReturn();

        WorkloadTokenResponse body = objectMapper.readValue(
                result.getResponse().getContentAsString(), WorkloadTokenResponse.class);
        Map<String, Object> claims = workloadTokenService.parseClaims(body.getToken());
        org.junit.jupiter.api.Assertions.assertEquals(body.getJti(), claims.get("jti"));
    }
}

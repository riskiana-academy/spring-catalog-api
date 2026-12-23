package com.budiluhur.spring.catalog.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@AutoConfigureMockMvc
@ActiveProfiles("owasp-demo")
class OwaspDemoTests {
    @Autowired
    private MockMvc mockMvc;

    private String login(String username, String password) throws Exception {
        String response = mockMvc.perform(post("/api/auth/demo-login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + new ObjectMapper().readTree(response).get("token").asText();
    }

    @Test
    void loginValidatesInputAndRejectsWrongPassword() throws Exception {
        mockMvc.perform(post("/api/auth/demo-login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"alice\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/demo-login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void ownershipCheckStopsIdor() throws Exception {
        String alice = login("alice", "alice123");
        String bob = login("bob", "bob123");
        mockMvc.perform(get("/api/demo/orders/fixed/101"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/demo/orders/vulnerable/102").header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.owner").value("bob"));
        mockMvc.perform(get("/api/demo/orders/fixed/102").header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/demo/orders/fixed/101").header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$.owner").value("alice"));
        mockMvc.perform(get("/api/demo/orders/fixed/102").header(HttpHeaders.AUTHORIZATION, bob))
                .andExpect(status().isOk()).andExpect(jsonPath("$.owner").value("bob"));
        mockMvc.perform(get("/api/demo/orders/fixed/999").header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isNotFound());
    }

    @Test
    void parameterizedQueryTreatsSqlInjectionAsLiteral() throws Exception {
        String alice = login("alice", "alice123");
        String payload = "' OR '1'='1";
        mockMvc.perform(get("/api/demo/search/vulnerable").param("name", payload)
                        .header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)));
        mockMvc.perform(get("/api/demo/search/fixed").param("name", payload)
                        .header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/api/demo/search/fixed").param("name", "Laptop")
                        .header(HttpHeaders.AUTHORIZATION, alice))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }
}

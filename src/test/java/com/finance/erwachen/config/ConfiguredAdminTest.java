package com.finance.erwachen.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** EZFIN-1: an admin supplied via configuration can log in; nobody else can. */
@SpringBootTest(properties = {
    "spring.datasource.password=",
    "app.admin.username=test-admin",
    "app.admin.password=test-only-pass"
})
@AutoConfigureMockMvc
class ConfiguredAdminTest {

    @Autowired
    MockMvc mvc;

    @Test
    void configuredAdminCanLogIn() throws Exception {
        mvc.perform(post("/login").param("username", "test-admin").param("password", "test-only-pass").with(csrf()))
                .andExpect(authenticated().withRoles("ADMIN", "USER"));
    }

    @Test
    void legacyAccountStillRejectedWhenAdminConfigured() throws Exception {
        mvc.perform(post("/login").param("username", "admin").param("password", "admin123").with(csrf()))
                .andExpect(unauthenticated());
    }
}

package com.finance.erwachen.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** EZFIN-1: the well-known built-in accounts must not authenticate when no admin is configured. */
@SpringBootTest(properties = "spring.datasource.password=")
@AutoConfigureMockMvc
class DefaultCredentialsRejectedTest {

    @Autowired
    MockMvc mvc;

    @Test
    void hardcodedAdminAccountIsRejectedByDefault() throws Exception {
        mvc.perform(post("/login").param("username", "admin").param("password", "admin123").with(csrf()))
                .andExpect(unauthenticated());
    }

    @Test
    void hardcodedUserAccountIsRejectedByDefault() throws Exception {
        mvc.perform(post("/login").param("username", "user").param("password", "user123").with(csrf()))
                .andExpect(unauthenticated());
    }
}

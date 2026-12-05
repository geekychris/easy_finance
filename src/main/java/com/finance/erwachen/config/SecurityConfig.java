package com.finance.erwachen.config;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends VaadinWebSecurity {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // Allow access to H2 console for development
        http.authorizeHttpRequests(auth -> 
            auth.requestMatchers("/h2-console/**").permitAll()
        );
        
        // Disable frame options for H2 console
        http.headers(headers -> headers.frameOptions(frameOptions -> frameOptions.sameOrigin()));
        
        // Disable CSRF for H2 console (development only)
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));
        
        // Configure Vaadin login
        setLoginView(http, "/login");
        
        super.configure(http);
    }

    /**
     * Creates the initial admin only when both APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD are
     * provided (environment / mounted secret). With nothing configured, no account exists and
     * nobody can log in. There is deliberately no fallback value.
     */
    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String adminUsername,
            @Value("${app.admin.password:}") String adminPassword) {
        InMemoryUserDetailsManager manager = new InMemoryUserDetailsManager();
        if (!adminUsername.isBlank() && !adminPassword.isBlank()) {
            manager.createUser(User.builder()
                    .username(adminUsername)
                    .password(passwordEncoder.encode(adminPassword))
                    .roles("ADMIN", "USER")
                    .build());
        } else {
            log.warn("No initial admin configured (APP_ADMIN_USERNAME / APP_ADMIN_PASSWORD); login is disabled");
        }
        return manager;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
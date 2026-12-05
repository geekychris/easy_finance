package com.finance.erwachen.security;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** EZFIN-2: dependencies on the classpath must be at or above the versions that fix known advisories. */
class DependencyVersionsTest {

    // {representative class, artifact id (jar file prefix), minimum fixed version}
    private static final String[][] MINIMUMS = {
        {"org.postgresql.Driver", "postgresql", "42.7.11"},
        {"org.apache.catalina.startup.Tomcat", "tomcat-embed-core", "10.1.58"},
        {"org.springframework.web.servlet.DispatcherServlet", "spring-webmvc", "6.1.14"},
        {"org.springframework.web.client.RestTemplate", "spring-web", "6.1.21"},
        {"org.springframework.context.ApplicationContext", "spring-context", "6.1.20"},
        {"org.springframework.security.web.FilterChainProxy", "spring-security-web", "6.2.7"},
        {"org.springframework.security.core.Authentication", "spring-security-core", "6.2.8"},
        {"org.springframework.security.crypto.password.PasswordEncoder", "spring-security-crypto", "6.2.10"},
        {"com.fasterxml.jackson.databind.ObjectMapper", "jackson-databind", "2.18.11"},
        {"com.fasterxml.jackson.core.JsonParser", "jackson-core", "2.18.11"},
        {"org.apache.commons.lang3.StringUtils", "commons-lang3", "3.18.0"},
        {"ch.qos.logback.classic.Logger", "logback-classic", "1.4.12"},
        {"ch.qos.logback.core.Appender", "logback-core", "1.5.34"},
    };

    @Test
    void dependenciesAreAtOrAboveFixedVersions() throws Exception {
        List<String> vulnerable = new ArrayList<>();
        for (String[] m : MINIMUMS) {
            File jar = new File(Class.forName(m[0]).getProtectionDomain().getCodeSource().getLocation().toURI());
            Matcher v = Pattern.compile("^" + Pattern.quote(m[1]) + "-(\\d+(?:\\.\\d+)*)").matcher(jar.getName());
            assertTrue(v.find(), "cannot read version of " + m[1] + " from " + jar.getName());
            if (compare(v.group(1), m[2]) < 0) {
                vulnerable.add(m[1] + " " + v.group(1) + " < " + m[2]);
            }
        }
        assertTrue(vulnerable.isEmpty(), "vulnerable dependency versions in use: " + vulnerable);
    }

    private static int compare(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? Integer.parseInt(x[i]) : 0;
            int q = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (p != q) {
                return Integer.compare(p, q);
            }
        }
        return 0;
    }
}

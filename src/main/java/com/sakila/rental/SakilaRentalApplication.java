package com.sakila.rental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Main entry point.
 *
 * Extends SpringBootServletInitializer so the application can be packaged
 * as a WAR file and deployed to an external servlet container (e.g. Tomcat),
 * while still being runnable directly with `mvn spring-boot:run` or
 * `java -jar` during development.
 */
@SpringBootApplication
public class SakilaRentalApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SakilaRentalApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(SakilaRentalApplication.class, args);
    }
}

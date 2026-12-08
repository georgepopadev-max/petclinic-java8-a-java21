package org.springframework.samples.petclinic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Entry point. Replaces the old PetclinicInitializer plus the XML contexts
 * (business-config, datasource-config, tools-config, mvc-core-config, mvc-view-config).
 * Persistence layer selection: spring.profiles.active = jpa (default) | jdbc | spring-data-jpa.
 */
@SpringBootApplication
@EnableCaching
public class PetClinicApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(PetClinicApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(PetClinicApplication.class);
    }
}

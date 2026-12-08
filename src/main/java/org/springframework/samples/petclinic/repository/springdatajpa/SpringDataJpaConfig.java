package org.springframework.samples.petclinic.repository.springdatajpa;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Enables the Spring Data repositories only when the spring-data-jpa profile is active. */
@Configuration
@Profile("spring-data-jpa")
@EnableJpaRepositories(basePackageClasses = SpringDataJpaConfig.class)
public class SpringDataJpaConfig {
}

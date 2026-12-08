package org.springframework.samples.petclinic.web;

import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.samples.petclinic.service.ClinicService;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * Web-layer test context: real controllers and web configuration, with ClinicService mocked.
 * Replaces mvc-core-config.xml + mvc-test-config.xml.
 */
@TestConfiguration
@EnableWebMvc
@ComponentScan(basePackageClasses = WebConfig.class)
class WebTestConfig {

    @Bean
    ClinicService clinicService() {
        return Mockito.mock(ClinicService.class);
    }
}

package org.springframework.samples.petclinic.web;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.handler.SimpleMappingExceptionResolver;

import java.util.Properties;

/**
 * Java equivalent of the old mvc-core-config.xml: welcome page, PetType formatter and error view.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final PetTypeFormatter petTypeFormatter;

    public WebConfig(PetTypeFormatter petTypeFormatter) {
        this.petTypeFormatter = petTypeFormatter;
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("welcome");
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatter(petTypeFormatter);
    }

    @Bean
    public SimpleMappingExceptionResolver exceptionResolver() {
        SimpleMappingExceptionResolver resolver = new SimpleMappingExceptionResolver();
        resolver.setDefaultErrorView("exception");
        resolver.setWarnLogCategory("warn");
        resolver.setExceptionMappings(new Properties());
        return resolver;
    }
}

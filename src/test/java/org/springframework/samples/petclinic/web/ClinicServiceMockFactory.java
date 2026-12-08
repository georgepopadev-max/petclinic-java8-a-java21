package org.springframework.samples.petclinic.web;

import org.mockito.Mockito;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.samples.petclinic.service.ClinicService;

/**
 * Exposes a Mockito mock as a typed bean. With Spring 6 the generic factory
 * method Mockito.mock(Class) declared in XML is no longer resolved as a
 * ClinicService candidate, so a FactoryBean with a known type replaces it.
 */
public class ClinicServiceMockFactory implements FactoryBean<ClinicService> {

    @Override
    public ClinicService getObject() {
        return Mockito.mock(ClinicService.class);
    }

    @Override
    public Class<?> getObjectType() {
        return ClinicService.class;
    }
}

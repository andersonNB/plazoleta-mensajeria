package com.pragma.mensajeria.config;

import com.pragma.mensajeria.model.sms.gateways.SmsSender;
import com.pragma.mensajeria.usecase.sendsms.SendSmsUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class UseCasesConfigTest {

    @Test
    void shouldRegisterUseCases() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(SmsSender.class, () -> sms -> { });
            context.register(UseCasesConfig.class);
            context.refresh();

            assertNotNull(context.getBean(SendSmsUseCase.class));
        }
    }
}

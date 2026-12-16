package com.pragma.mensajeria.api;

import com.pragma.mensajeria.model.constants.ErrorMessages;
import com.pragma.mensajeria.model.exception.SmsNotSentException;
import com.pragma.mensajeria.model.sms.Sms;
import com.pragma.mensajeria.model.sms.gateways.SmsSender;
import com.pragma.mensajeria.usecase.sendsms.SendSmsUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
@Import(SendSmsUseCase.class)
class ApiRestTest {

    private static final String BODY = """
            {"telefono": "+573001112233", "mensaje": "Tu pedido esta listo"}
            """;

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private SmsSender smsSender;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private static MockHttpServletRequestBuilder sendSms(String rol, String body) {
        return post("/api/sms").header("Authorization", JwtTestTokens.bearer(7L, rol))
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test
    void shouldAcceptSmsFromEmployee() throws Exception {
        mvc.perform(sendSms("EMPLEADO", BODY)).andExpect(status().isAccepted());

        ArgumentCaptor<Sms> captor = ArgumentCaptor.forClass(Sms.class);
        verify(smsSender).send(captor.capture());
        assertEquals("+573001112233", captor.getValue().getTelefono());
        assertEquals("Tu pedido esta listo", captor.getValue().getMensaje());
    }

    @ParameterizedTest
    @CsvSource({"CLIENTE", "PROPIETARIO", "ADMINISTRADOR"})
    void shouldForbidOtherRoles(String rol) throws Exception {
        mvc.perform(sendSms(rol, BODY)).andExpect(status().isForbidden());

        verifyNoInteractions(smsSender);
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        mvc.perform(post("/api/sms").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnBadRequestWhenPhoneIsInvalid() throws Exception {
        mvc.perform(sendSms("EMPLEADO", "{\"telefono\": \"abc\", \"mensaje\": \"hola\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(ErrorMessages.INVALID_PHONE));
    }

    @Test
    void shouldReturnServiceUnavailableWhenSmsFails() throws Exception {
        doThrow(new SmsNotSentException(ErrorMessages.SMS_NOT_SENT, null)).when(smsSender).send(any());

        mvc.perform(sendSms("EMPLEADO", BODY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(ErrorMessages.SMS_NOT_SENT));
    }
}

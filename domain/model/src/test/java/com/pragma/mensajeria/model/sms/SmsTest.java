package com.pragma.mensajeria.model.sms;

import com.pragma.mensajeria.model.constants.ErrorMessages;
import com.pragma.mensajeria.model.exception.BusinessException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SmsTest {

    private static Sms sms(String telefono, String mensaje) {
        return Sms.builder().telefono(telefono).mensaje(mensaje).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"+573001112233", "3001112233"})
    void shouldAcceptValidSms(String telefono) {
        assertDoesNotThrow(sms(telefono, "Tu pedido esta listo")::validate);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"+5730011122334", "300-111", "abc", "+"})
    void shouldRejectInvalidPhone(String telefono) {
        Sms sms = sms(telefono, "Tu pedido esta listo");

        BusinessException error = assertThrows(BusinessException.class, sms::validate);

        assertEquals(ErrorMessages.INVALID_PHONE, error.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldRejectMissingMessage(String mensaje) {
        Sms sms = sms("+573001112233", mensaje);

        BusinessException error = assertThrows(BusinessException.class, sms::validate);

        assertEquals(ErrorMessages.MESSAGE_REQUIRED, error.getMessage());
    }
}

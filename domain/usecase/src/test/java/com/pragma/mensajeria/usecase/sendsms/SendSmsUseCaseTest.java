package com.pragma.mensajeria.usecase.sendsms;

import com.pragma.mensajeria.model.exception.BusinessException;
import com.pragma.mensajeria.model.sms.Sms;
import com.pragma.mensajeria.model.sms.gateways.SmsSender;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SendSmsUseCaseTest {

    @Mock
    private SmsSender smsSender;

    @InjectMocks
    private SendSmsUseCase useCase;

    @Test
    void shouldSendValidSms() {
        Sms sms = new Sms("+573001112233", "Tu pedido esta listo");

        useCase.execute(sms);

        verify(smsSender).send(sms);
    }

    @Test
    void shouldNotSendInvalidSms() {
        Sms sms = new Sms("abc", "Tu pedido esta listo");

        assertThrows(BusinessException.class, () -> useCase.execute(sms));

        verifyNoInteractions(smsSender);
    }
}

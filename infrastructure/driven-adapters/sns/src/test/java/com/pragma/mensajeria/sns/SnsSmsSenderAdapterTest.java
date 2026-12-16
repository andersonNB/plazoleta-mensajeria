package com.pragma.mensajeria.sns;

import com.pragma.mensajeria.model.constants.ErrorMessages;
import com.pragma.mensajeria.model.exception.SmsNotSentException;
import com.pragma.mensajeria.model.sms.Sms;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SnsSmsSenderAdapterTest {

    private static final String TOPIC_ARN = "arn:aws:sns:us-east-1:000000000000:pedido-listo";
    private static final Sms SMS = new Sms("+573001112233", "Tu pedido esta listo");

    @Mock
    private SnsClient snsClient;

    @Captor
    private ArgumentCaptor<Consumer<PublishRequest.Builder>> captor;

    private SnsSmsSenderAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new SnsSmsSenderAdapter(snsClient, TOPIC_ARN);
    }

    @Test
    void shouldPublishMessageWithPhoneAttribute() {
        adapter.send(SMS);

        verify(snsClient).publish(captor.capture());
        PublishRequest request = PublishRequest.builder().applyMutation(captor.getValue()).build();
        assertEquals(TOPIC_ARN, request.topicArn());
        assertEquals("Tu pedido esta listo", request.message());
        assertEquals("+573001112233", request.messageAttributes().get("telefono").stringValue());
        assertEquals("String", request.messageAttributes().get("telefono").dataType());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldTranslateSdkErrorToDomainException() {
        SdkClientException cause = SdkClientException.create("sin conexion");
        when(snsClient.publish(any(Consumer.class))).thenThrow(cause);

        SmsNotSentException error = assertThrows(SmsNotSentException.class, () -> adapter.send(SMS));

        assertEquals(ErrorMessages.SMS_NOT_SENT, error.getMessage());
        assertSame(cause, error.getCause());
    }
}

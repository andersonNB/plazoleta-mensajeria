package com.pragma.mensajeria.sns;

import com.pragma.mensajeria.model.constants.ErrorMessages;
import com.pragma.mensajeria.model.exception.SmsNotSentException;
import com.pragma.mensajeria.model.sms.Sms;
import com.pragma.mensajeria.model.sms.gateways.SmsSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;

import java.util.Map;

@Component
public class SnsSmsSenderAdapter implements SmsSender {

    private static final String PHONE_ATTRIBUTE = "telefono";
    private static final String STRING_TYPE = "String";

    private final SnsClient snsClient;
    private final String topicArn;


    public SnsSmsSenderAdapter(SnsClient snsClient, @Value("${aws.sns.topic-arn}") String topicArn) {

        this.snsClient = snsClient;
        this.topicArn = topicArn;

    }

    @Override
    public void send(Sms sms) {

        MessageAttributeValue telefono = MessageAttributeValue.builder()
                .dataType(STRING_TYPE)
                .stringValue(sms.getTelefono())
                .build();


        try {

            snsClient.publish(request ->
                    request.topicArn(topicArn)
                            .message(sms.getMensaje())
                            .messageAttributes(Map.of(PHONE_ATTRIBUTE, telefono)));

        } catch (SdkException e) {
            throw new SmsNotSentException(ErrorMessages.SMS_NOT_SENT, e);
        }
    }
}

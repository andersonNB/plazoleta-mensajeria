package com.pragma.mensajeria.usecase.sendsms;

import com.pragma.mensajeria.model.sms.Sms;
import com.pragma.mensajeria.model.sms.gateways.SmsSender;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SendSmsUseCase {

    private final SmsSender smsSender;

    public void execute(Sms sms) {
        sms.validate();
        smsSender.send(sms);
    }

}

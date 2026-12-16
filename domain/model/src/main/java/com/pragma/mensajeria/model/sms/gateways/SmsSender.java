package com.pragma.mensajeria.model.sms.gateways;

import com.pragma.mensajeria.model.sms.Sms;

public interface SmsSender {

    void send(Sms sms);

}

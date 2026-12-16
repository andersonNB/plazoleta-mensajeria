package com.pragma.mensajeria.api.dto;

import com.pragma.mensajeria.model.sms.Sms;

public record SendSmsRequest(String telefono, String mensaje) {

    public Sms toDomain(){
        return Sms.builder()
                .telefono(telefono)
                .mensaje(mensaje)
                .build();
    }

}

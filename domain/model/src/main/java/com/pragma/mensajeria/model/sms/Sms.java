package com.pragma.mensajeria.model.sms;

import com.pragma.mensajeria.model.constants.ErrorMessages;
import com.pragma.mensajeria.model.constants.ValidationPatterns;
import com.pragma.mensajeria.model.validation.DomainValidator;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder(toBuilder = true)
public class Sms {

    private final String telefono;
    private final String mensaje;


    public void validate() {
        DomainValidator.requireMatch(telefono, ValidationPatterns.PHONE, ErrorMessages.INVALID_PHONE);
        DomainValidator.requireText(mensaje, ErrorMessages.MESSAGE_REQUIRED);
    }

}

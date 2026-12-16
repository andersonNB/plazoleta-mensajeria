package com.pragma.mensajeria.api;

import com.pragma.mensajeria.api.dto.SendSmsRequest;
import com.pragma.mensajeria.usecase.sendsms.SendSmsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private final SendSmsUseCase sendSmsUseCase;


    @PostMapping("/sms")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void sendSms(@RequestBody SendSmsRequest request) {
        sendSmsUseCase.execute(request.toDomain());
    }


}

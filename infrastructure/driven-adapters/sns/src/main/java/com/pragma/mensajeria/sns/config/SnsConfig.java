package com.pragma.mensajeria.sns.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

import java.net.URI;
import java.time.Duration;

@Configuration
public class SnsConfig {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);


    @Bean
    public SnsClient snsClient(@Value("${aws.region}") String region, @Value("${aws.endpoint}") String endpoint) {


        return SnsClient.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .overrideConfiguration(config -> config.apiCallTimeout(TIMEOUT))
                .build();

    }

}

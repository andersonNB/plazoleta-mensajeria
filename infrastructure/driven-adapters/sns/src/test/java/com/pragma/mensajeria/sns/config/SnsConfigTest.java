package com.pragma.mensajeria.sns.config;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;

import java.net.URI;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SnsConfigTest {

    @Test
    void shouldPointClientToConfiguredRegionAndEndpoint() {
        try (SnsClient client = new SnsConfig().snsClient("us-east-1", "https://127.0.0.1:9297")) {
            assertEquals(Region.US_EAST_1, client.serviceClientConfiguration().region());
            assertEquals(URI.create("https://127.0.0.1:9297"),
                    client.serviceClientConfiguration().endpointOverride().orElseThrow());
        }
    }
}

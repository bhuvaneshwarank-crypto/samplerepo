package org.example.lcma.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Configuration
public class GatewayConfig {

    /**
     * Builds a RestTemplate that accepts ANY Content-Type as raw byte[].
     *
     * The default ByteArrayHttpMessageConverter only handles application/octet-stream and star/star.
     * This means Excel (application/vnd.openxmlformats-officedocument.spreadsheetml.sheet),
     * PDF (application/pdf), and other binary types would fail to be deserialized, causing
     * a "Could not render responses" error in Swagger and 502 errors from the gateway.
     *
     * By registering a ByteArrayHttpMessageConverter that supports ALL media types (*/*),
     * the gateway can pass through any binary response from downstream services unchanged.
     */
    private static RestTemplate buildRestTemplate() {
        ByteArrayHttpMessageConverter byteConverter = new ByteArrayHttpMessageConverter();
        // Accept every Content-Type as raw bytes — this is safe for a proxy
        byteConverter.setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));

        RestTemplate restTemplate = new RestTemplate();
        // Put the byte[] converter FIRST so it wins over any other converter for all types
        restTemplate.getMessageConverters().add(0, byteConverter);
        return restTemplate;
    }

    @Bean
    @LoadBalanced
    public RestTemplate loadBalancedRestTemplate() {
        return buildRestTemplate();
    }

    @Bean
    public RestTemplate localRestTemplate() {
        return buildRestTemplate();
    }
}

package com.credeer.kyc.integration.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class ApiClientConfig {
    
    @Value("${integration.taj.api-key:}")
    private String tajApiKey;
    
    @Value("${integration.immigration.api-key:}")
    private String immigrationApiKey;
    
    @Value("${integration.ita.api-key:}")
    private String itaApiKey;
    
    @Value("${integration.eoj.api-key:}")
    private String eojApiKey;
    
    @Value("${integration.postal.api-key:}")
    private String postalApiKey;

    @Bean("tajRestTemplate")
    public RestTemplate tajRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of(createAuthInterceptor(tajApiKey, "X-API-Key")));
        return restTemplate;
    }
    
    @Bean("immigrationRestTemplate")
    public RestTemplate immigrationRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of(createAuthInterceptor(immigrationApiKey, "Authorization")));
        return restTemplate;
    }
    
    @Bean("itaRestTemplate")
    public RestTemplate itaRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of(createAuthInterceptor(itaApiKey, "X-API-Key")));
        return restTemplate;
    }
    
    @Bean("eojRestTemplate")
    public RestTemplate eojRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of(createAuthInterceptor(eojApiKey, "X-API-Key")));
        return restTemplate;
    }
    
    @Bean("postalRestTemplate")
    public RestTemplate postalRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        restTemplate.setInterceptors(List.of(createAuthInterceptor(postalApiKey, "X-API-Key")));
        return restTemplate;
    }
    
    @Bean("truliooRestTemplate")
    public RestTemplate truliooRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        // Trulioo uses custom header authentication
        return restTemplate;
    }
    
    private ClientHttpRequestInterceptor createAuthInterceptor(String apiKey, String headerName) {
        return (request, body, execution) -> {
            if (apiKey != null && !apiKey.trim().isEmpty()) {
                String authValue = headerName.equals("Authorization") ? "Bearer " + apiKey : apiKey;
                request.getHeaders().add(headerName, authValue);
            }
            request.getHeaders().add(HttpHeaders.USER_AGENT, "Credeer-KYC/1.0");
            request.getHeaders().add(HttpHeaders.ACCEPT, "application/json");
            request.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
            return execution.execute(request, body);
        };
    }
}
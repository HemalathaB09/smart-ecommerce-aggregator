
package com.smartcommerce.smart_commerce.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Service
public class FakeReviewService {

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> checkReview(String review) {

        String url = "http://127.0.0.1:5000/predict";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("review", review);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map<String, Object>> response =
                restTemplate.exchange(
                        url,
                        org.springframework.http.HttpMethod.POST,
                        request,
                        new org.springframework.core.ParameterizedTypeReference<Map<String, Object>>() {}
                );

        return response.getBody();
    }
}

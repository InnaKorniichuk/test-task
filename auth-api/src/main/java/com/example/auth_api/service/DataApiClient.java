package com.example.auth_api.service;

import com.example.auth_api.dto.TransformRequest;
import com.example.auth_api.dto.TransformResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class DataApiClient {

    private static final Logger log = LoggerFactory.getLogger(DataApiClient.class);

    private final RestClient client;

    public DataApiClient(RestClient dataApiRestClient) {
        this.client = dataApiRestClient;
    }

    public String transform(String text) {
        TransformResponse resp;
        try {
            resp = client.post()
                    .uri("/api/transform")
                    .body(new TransformRequest(text))
                    .retrieve()
                    .body(TransformResponse.class);
        } catch (RestClientException e) {
            log.error("data-api call failed", e);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "data-api call failed");
        }
        if (resp == null || resp.result() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from data-api");
        }
        return resp.result();
    }
}
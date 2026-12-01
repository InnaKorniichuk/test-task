package com.example.auth_api.controller;

import com.example.auth_api.dto.ProcessRequest;
import com.example.auth_api.dto.ProcessResponse;
import com.example.auth_api.model.ProcessingLog;
import com.example.auth_api.repository.ProcessingLogRepository;
import com.example.auth_api.service.DataApiClient;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProcessController {
    private final DataApiClient dataApi;
    private final ProcessingLogRepository logs;

    public ProcessController(DataApiClient dataApi, ProcessingLogRepository logs) {
        this.dataApi = dataApi;
        this.logs = logs;
    }

    @PostMapping("/process")
    public ProcessResponse process(@Valid @RequestBody ProcessRequest req, Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        String result = dataApi.transform(req.text());
        logs.save(new ProcessingLog(userId, req.text(), result));
        return new ProcessResponse(result);
    }
}

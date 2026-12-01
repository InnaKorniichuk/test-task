package com.example.data_api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TransformController {

    public record TransformRequest(@NotNull @Size(max = 10000) String text) {}
    public record TransformResponse(String result) {}

    @PostMapping("/transform")
    public TransformResponse transform(@Valid @RequestBody TransformRequest req) {
        String result = new StringBuilder(req.text()).reverse().toString().toUpperCase(Locale.ROOT);
        return new TransformResponse(result);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<Map<String, String>> badRequest() {
        return ResponseEntity.badRequest().body(Map.of("error", "Invalid request"));
    }
}


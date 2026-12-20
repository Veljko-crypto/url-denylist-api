package com.example.backend.controller;

import com.example.backend.service.AllowlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/allowlist")
public class AllowlistController {

    @Autowired
    private AllowlistService allowlistService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> addToAllowlist(@RequestBody List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        allowlistService.addUrls(urls);
        Map<String, Object> response = new HashMap<>();
        response.put("urls_added", urls);
        response.put("message", "URLs added to the allowlist");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<String>> getAllowlist() {
        List<String> urls = allowlistService.getAllAllowlistEntries()
                .stream()
                .map(entry -> entry.getUrl())
                .distinct()
                .collect(Collectors.toList());
        return ResponseEntity.ok(urls);
    }
}

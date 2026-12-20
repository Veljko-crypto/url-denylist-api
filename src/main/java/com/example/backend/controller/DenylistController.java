package com.example.backend.controller;

import com.example.backend.service.DenylistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DenylistController {

    @Autowired
    private DenylistService denylistService;

    @GetMapping("/denylist")
    public ResponseEntity<List<String>> getDenylist() {
        List<String> filteredUrls = denylistService.getFilteredDenylist();
        return ResponseEntity.ok(filteredUrls);
    }
}

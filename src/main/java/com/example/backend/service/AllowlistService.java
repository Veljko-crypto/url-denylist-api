package com.example.backend.service;

import com.example.backend.model.AllowlistEntry;
import com.example.backend.repository.AllowlistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AllowlistService {

    @Autowired
    private AllowlistRepository allowlistRepository;

    public void addUrls(List<String> urls) {
        for (String url : urls) {
            allowlistRepository.addUrl(url);
        }
    }

    public List<AllowlistEntry> getAllAllowlistEntries() {
        return allowlistRepository.findAll();
    }

}

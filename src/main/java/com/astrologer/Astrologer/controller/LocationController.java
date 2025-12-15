package com.astrologer.Astrologer.controller;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/geo")
public class LocationController {

    @GetMapping("/search")
    public ResponseEntity<?> search(@RequestParam String q) {

        String url = "https://nominatim.openstreetmap.org/search?format=json&q=" + q;

        RestTemplate rest = new RestTemplate();
        ResponseEntity<String> response = rest.getForEntity(url, String.class);

        return ResponseEntity.ok(response.getBody());
    }
}
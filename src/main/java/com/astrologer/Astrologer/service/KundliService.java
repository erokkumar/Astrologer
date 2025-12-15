package com.astrologer.Astrologer.service;

import com.astrologer.Astrologer.entity.KundliEntity;
import com.astrologer.Astrologer.repository.KundliRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class KundliService {

    @Autowired
    private KundliRepository repo;

    private final ObjectMapper mapper = new ObjectMapper();

    public void saveKundli(String userId, Map<String, Object> kundli) {
        try {
            String json = mapper.writeValueAsString(kundli);

            KundliEntity entity = new KundliEntity();
            entity.setUserId(userId);
            entity.setJson(json);

            repo.save(entity);

        } catch (Exception e) {
            throw new RuntimeException("Failed to save kundli", e);
        }
    }


    public Map getLatestForUser(String userId) {
        try {
            return repo.findTopByUserIdOrderByCreatedAtDesc(userId)
                    .map(e -> {
                        try {
                            return mapper.readValue(e.getJson(), Map.class);
                        } catch (JsonProcessingException ex) {
                            throw new RuntimeException(ex);
                        }
                    })
                    .orElse(Map.of("error", "No kundli found"));
        } catch (Exception e) {
            return Map.of("error", "Failed to parse saved kundli");
        }
    }
}

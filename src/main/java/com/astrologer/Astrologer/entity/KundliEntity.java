package com.astrologer.Astrologer.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "kundli")
public class KundliEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String userId;

    @Column(columnDefinition = "TEXT")
    private String json;

    private LocalDateTime createdAt = LocalDateTime.now();
}

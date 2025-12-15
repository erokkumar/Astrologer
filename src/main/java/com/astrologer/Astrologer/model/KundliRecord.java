package com.astrologer.Astrologer.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "kundli_records")
public class KundliRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String userId;        // store user.id (UUID string)

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String kundliJson;    // full kundli JSON

    private LocalDateTime createdAt = LocalDateTime.now();
}

package com.astrologer.Astrologer.repository;

import com.astrologer.Astrologer.entity.KundliEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KundliRepository extends JpaRepository<KundliEntity, String> {

    Optional<KundliEntity> findTopByUserIdOrderByCreatedAtDesc(String userId);
}

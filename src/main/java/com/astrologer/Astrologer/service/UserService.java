package com.astrologer.Astrologer.service;

import com.astrologer.Astrologer.dto.UserDto;
import com.astrologer.Astrologer.entity.User;
import com.astrologer.Astrologer.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByProvider(String provider, String providerId) {
        return userRepository.findByProviderAndProviderId(provider, providerId);
    }
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }


    // Register local user (email + password)
    public User registerLocal(String name, String email, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setProvider("LOCAL");
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        userRepository.save(u);
        return u;
    }

    // Register or update social login user (Google/Facebook)
    // dob may be null
    public User registerOrUpdateSocial(String provider, String providerId, String name, String email, String pictureUrl, LocalDate dob, boolean emailVerified) {
        Optional<User> existing = userRepository.findByProviderAndProviderId(provider, providerId);
        if (existing.isPresent()) {
            User u = existing.get();
            boolean changed = false;
            if (name != null && !name.equals(u.getName())) { u.setName(name); changed = true; }
            if (pictureUrl != null && !pictureUrl.equals(u.getPictureUrl())) { u.setPictureUrl(pictureUrl); changed = true; }
            if (dob != null && u.getDateOfBirth() == null) { u.setDateOfBirth(dob); changed = true; }
            if (emailVerified) { u.setEmailVerified(true); changed = true; }
            if (changed) {
                u.setUpdatedAt(java.time.Instant.now());
                userRepository.save(u);
            }
            return u;
        } else {
            // if user with same email exists (registered locally), attach providerId instead of creating duplicate
            if (email != null) {
                Optional<User> byEmail = userRepository.findByEmail(email);
                if (byEmail.isPresent()) {
                    User u = byEmail.get();
                    u.setProvider(provider);
                    u.setProviderId(providerId);
                    if (pictureUrl != null) u.setPictureUrl(pictureUrl);
                    if (dob != null && u.getDateOfBirth() == null) u.setDateOfBirth(dob);
                    if (emailVerified) u.setEmailVerified(true);
                    userRepository.save(u);
                    return u;
                }
            }

            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setProvider(provider);
            u.setProviderId(providerId);
            u.setPictureUrl(pictureUrl);
            u.setDateOfBirth(dob);
            u.setEmailVerified(emailVerified);
            userRepository.save(u);
            return u;
        }
    }

    public UserDto toDto(User u) {
        if (u == null) return null;
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getPictureUrl(), u.getDateOfBirth(), u.getProvider());
    }

    // Validate local login credentials (returns user if ok)
    public Optional<User> validateLocalLogin(String email, String rawPassword) {
        Optional<User> opt = userRepository.findByEmail(email);
        if (opt.isEmpty()) return Optional.empty();
        User u = opt.get();
        if (!"LOCAL".equals(u.getProvider()) && u.getPasswordHash() == null) {
            // user registered via social
            return Optional.empty();
        }
        if (passwordEncoder.matches(rawPassword, u.getPasswordHash())) {
            return Optional.of(u);
        }
        return Optional.empty();
    }

    // update DOB (used after social login if DOB missing)
    public User updateDob(String userId, LocalDate dob) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setDateOfBirth(dob);
        u.setUpdatedAt(java.time.Instant.now());
        userRepository.save(u);
        return u;
    }
}

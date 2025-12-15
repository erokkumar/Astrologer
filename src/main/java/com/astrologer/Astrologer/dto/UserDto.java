package com.astrologer.Astrologer.dto;

import java.time.LocalDate;

public class UserDto {
    private String id;
    private String name;
    private String email;
    private String pictureUrl;
    private LocalDate dateOfBirth;
    private String provider;

    public UserDto() {}

    public UserDto(String id, String name, String email, String pictureUrl, LocalDate dateOfBirth, String provider) {
        this.id = id; this.name = name; this.email = email; this.pictureUrl = pictureUrl;
        this.dateOfBirth = dateOfBirth; this.provider = provider;
    }

    // getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPictureUrl() { return pictureUrl; }
    public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }
    public java.time.LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(java.time.LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
}

package com.astrologer.Astrologer.controller;

import com.astrologer.Astrologer.jwt.JwtService;
import com.astrologer.Astrologer.service.UserService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/auth/oauth")
public class GoogleAuthController {

    @Value("${google.client.id}")
    private String googleClientId; // set in application.properties

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    private final String TOKENINFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";

    /**
     * Request body:
     * { "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..." }
     */
    @PostMapping("/google")
    public ResponseEntity<?> loginWithGoogle(@RequestBody Map<String, String> body) {
        String idToken = body.get("idToken");
        if (idToken == null || idToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "idToken required"));
        }

        RestTemplate rest = new RestTemplate();
        String url = TOKENINFO_URL + idToken;
        ResponseEntity<String> resp;
        try {
            resp = rest.getForEntity(url, String.class);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid id_token"));
        }

        if (resp.getStatusCode() != HttpStatus.OK) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid id_token"));
        }

        JSONObject tokenInfo = new JSONObject(resp.getBody());

        // Mandatory checks
        String aud = tokenInfo.optString("aud", null);
        if (aud == null || !aud.equals(googleClientId)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token audience mismatch"));
        }

        // Extract fields
        String sub = tokenInfo.optString("sub", null); // google user id
        String email = tokenInfo.optString("email", null);
        boolean emailVerified = "true".equalsIgnoreCase(tokenInfo.optString("email_verified", "false"));
        String name = tokenInfo.optString("name", null);
        String picture = tokenInfo.optString("picture", null);

        // DOB is NOT provided by tokeninfo normally. Leave null.
        LocalDate dob = null;

        // Register or update user
        var user = userService.registerOrUpdateSocial(
                "GOOGLE",
                sub,
                name,
                email,
                picture,
                dob,
                emailVerified);

        // Issue JWT
        String token = jwtService.generateToken(user.getId(), Map.of("email", user.getEmail(), "provider", "GOOGLE"));

        ResponseCookie cookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(7 * 24 * 60 * 60)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(Map.of(
                        "ok", true,
                        "token", token,
                        "user", userService.toDto(user)));
    }
}

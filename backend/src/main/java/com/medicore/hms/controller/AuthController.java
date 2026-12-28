package com.medicore.hms.controller;

import com.medicore.hms.dto.LoginRequest;
import com.medicore.hms.dto.RegisterRequest;
import com.medicore.hms.dto.Session;
import com.medicore.hms.dto.UserView;
import com.medicore.hms.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    private final long ttlHours;
    private final boolean secure;

    public AuthController(AuthService service, @Value("${app.jwt.ttl-hours}") long ttlHours,
                          @Value("${app.cookie-secure:false}") boolean secure) {
        this.service = service;
        this.ttlHours = ttlHours;
        this.secure = secure;
    }

    /** The JWT travels only in an HttpOnly cookie, so page scripts cannot read it. */
    @PostMapping("/register")
    public ResponseEntity<UserView> register(@Valid @RequestBody RegisterRequest req) {
        Session s = service.register(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie(s.token(), ttlHours * 3600)).body(s.user());
    }

    @PostMapping("/login")
    public ResponseEntity<UserView> login(@Valid @RequestBody LoginRequest req) {
        Session s = service.login(req);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(s.token(), ttlHours * 3600)).body(s.user());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE, cookie("", 0)).build();
    }

    private String cookie(String value, long seconds) {
        return ResponseCookie.from("medicore_token", value).httpOnly(true).secure(secure)
                .sameSite("Strict").path("/").maxAge(seconds).build().toString();
    }

    @GetMapping("/me")
    public UserView me(Authentication auth) {
        return service.me(Long.valueOf(auth.getName()));
    }
}

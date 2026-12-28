package com.medicore.hms.service;

import com.medicore.hms.dto.LoginRequest;
import com.medicore.hms.dto.RegisterRequest;
import com.medicore.hms.dto.Session;
import com.medicore.hms.dto.UserView;
import com.medicore.hms.entity.Role;
import com.medicore.hms.entity.User;
import com.medicore.hms.exception.ApiException;
import com.medicore.hms.repository.UserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Clock clock;
    private final long ttlHours;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder encoder, Clock clock,
                          @Value("${app.jwt.ttl-hours}") long ttlHours) {
        this.users = users;
        this.passwords = passwords;
        this.encoder = encoder;
        this.clock = clock;
        this.ttlHours = ttlHours;
    }

    /** Self-registration always creates a patient. Doctors are created by the admin. */
    public Session register(RegisterRequest req) {
        if (users.existsByEmailIgnoreCase(req.email().trim())) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPhone(req.phone());
        user.setPasswordHash(passwords.encode(req.password()));
        user.setRole(Role.PATIENT);
        return session(users.save(user));
    }

    public Session login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .filter(User::isActive)
                .filter(u -> passwords.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Incorrect email or password"));
        return session(user);
    }

    public UserView me(Long userId) {
        return users.findById(userId).map(UserView::of)
                .orElseThrow(() -> ApiException.notFound("User"));
    }

    private Session session(User user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(ttlHours)))
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new Session(token, UserView.of(user));
    }
}

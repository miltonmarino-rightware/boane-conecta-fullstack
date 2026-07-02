package mz.gov.boaneconecta.auth.service;

import mz.gov.boaneconecta.auth.entity.RefreshToken;
import mz.gov.boaneconecta.auth.repository.RefreshTokenRepository;
import mz.gov.boaneconecta.core.security.JwtService;
import mz.gov.boaneconecta.users.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import mz.gov.boaneconecta.core.utils.HashUtils;

@Service
public class RefreshTokenService {

    @Value("${app.jwt.refresh-expiration}")
    private Long refreshTokenDurationMs;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtService jwtService;

    public Optional<RefreshToken> findByToken(String token) {
        String tokenHash = HashUtils.sha256(token);
        return refreshTokenRepository.findByTokenHash(tokenHash);
    }

    @Transactional
    public RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.ofInstant(Instant.ofEpochMilli(new java.util.Date().getTime() + refreshTokenDurationMs * 1000), ZoneOffset.UTC));
        String rawToken = HashUtils.generateSecureRandomToken();
        refreshToken.setTokenHash(HashUtils.sha256(rawToken));

        RefreshToken savedRefreshToken = refreshTokenRepository.save(refreshToken);
        savedRefreshToken.setTokenHash(rawToken); // Set the raw token to the entity for returning to the client
        return savedRefreshToken;
    }

    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiresAt().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new RuntimeException(token.getTokenHash() + " Refresh token was expired. Please make a new signin request");
        }
        return token;
    }

    @Transactional
    public void deleteByUserId(UUID userId) {
        // Assuming you have a method to find user by ID in UserRepository
        // For now, we'll just delete by user object if available.
        // This needs to be updated once UserRepository is properly injected.
    }

    @Transactional
    public void revokeRefreshToken(RefreshToken token) {
        token.setRevokedAt(LocalDateTime.now());
        refreshTokenRepository.save(token);
    }

    @Transactional
    public int deleteByUser(User user) {
        refreshTokenRepository.deleteByUser(user);
        return 1; // Indicate success
    }
}

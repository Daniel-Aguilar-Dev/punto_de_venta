package mx.edu.utez.service_punto_de_venta.usuario.service;

import mx.edu.utez.service_punto_de_venta.usuario.entity.RefreshToken;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;
import mx.edu.utez.service_punto_de_venta.usuario.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repository;
    private final long refreshTokenMs;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository repository,
                               @Value("${app.jwt.refresh-token-ms:604800000}") long refreshTokenMs) {
        this.repository = repository; this.refreshTokenMs = refreshTokenMs;
    }

    @Transactional
    public String create(Usuario usuario) { return create(usuario, UUID.randomUUID()); }

    @Transactional
    public Rotation rotate(String rawToken) {
        RefreshToken stored = repository.findForUpdateByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Refresh token inválido o expirado"));
        if (stored.getRevokedAt() != null) {
            repository.findByFamilyIdAndRevokedAtIsNull(stored.getFamilyId()).forEach(t -> t.setRevokedAt(Instant.now()));
            return null;
        }
        if (stored.getExpiresAt().isBefore(Instant.now()) || !Boolean.TRUE.equals(stored.getUsuario().getActivo())) {
            stored.setRevokedAt(Instant.now());
            return null;
        }
        stored.setRevokedAt(Instant.now());
        return new Rotation(stored.getUsuario(), create(stored.getUsuario(), stored.getFamilyId()));
    }

    @Transactional
    public void revoke(String rawToken) {
        repository.findForUpdateByTokenHash(hash(rawToken)).ifPresent(token -> {
            repository.findByFamilyIdAndRevokedAtIsNull(token.getFamilyId()).forEach(t -> t.setRevokedAt(Instant.now()));
        });
    }

    private String create(Usuario usuario, UUID familyId) {
        byte[] bytes = new byte[48]; random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        RefreshToken token = new RefreshToken();
        token.setUsuario(usuario); token.setFamilyId(familyId); token.setTokenHash(hash(raw));
        token.setExpiresAt(Instant.now().plusMillis(refreshTokenMs));
        repository.save(token);
        return raw;
    }

    private String hash(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception ex) { throw new IllegalStateException("No fue posible procesar el refresh token", ex); }
    }

    public record Rotation(Usuario usuario, String refreshToken) {}
}

package mx.edu.utez.service_punto_de_venta.usuario.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import mx.edu.utez.service_punto_de_venta.usuario.entity.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long accessTokenMs;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.access-token-ms:900000}") long accessTokenMs) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        if (keyBytes.length < 32) throw new IllegalArgumentException("PV_JWT_SECRET debe contener al menos 256 bits en Base64");
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenMs = accessTokenMs;
    }

    public String createAccessToken(Usuario usuario) {
        Instant now = Instant.now();
        return Jwts.builder().subject(usuario.getUsername())
                .claim("role", usuario.getRol().getNombre())
                .claim("type", "access")
                .issuedAt(Date.from(now)).expiration(Date.from(now.plusMillis(accessTokenMs)))
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    public String getSubject(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean isAccessToken(String token) {
        return "access".equals(Jwts.parser().verifyWith(key).build().parseSignedClaims(token)
                .getPayload().get("type", String.class));
    }

    public long getAccessTokenMs() { return accessTokenMs; }
}

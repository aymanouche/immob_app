package fr.horizon.agence.security;

import fr.horizon.agence.config.JwtProperties;
import fr.horizon.agence.domain.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final JwtProperties proprietes;
    private final SecretKey cle;

    public JwtService(JwtProperties proprietes) {
        this.proprietes = proprietes;
        byte[] octets = proprietes.secret().getBytes(StandardCharsets.UTF_8);
        if (octets.length < 32) {
            throw new IllegalStateException("JWT_SECRET doit contenir au moins 32 caractères.");
        }
        this.cle = Keys.hmacShaKeyFor(octets);
    }

    public String generer(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        return Jwts.builder()
                .subject(utilisateur.getEmail())
                .claim("uid", utilisateur.getId())
                .claim("role", utilisateur.getRole().name())
                .claim("ver", utilisateur.getTokenVersion())
                .issuedAt(Date.from(maintenant))
                .expiration(Date.from(maintenant.plus(proprietes.validiteHeures(), ChronoUnit.HOURS)))
                .signWith(cle)
                .compact();
    }

    public Claims lire(String jeton) {
        return Jwts.parser().verifyWith(cle).build().parseSignedClaims(jeton).getPayload();
    }
}

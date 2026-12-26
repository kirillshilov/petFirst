package org.example.petFirst.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.example.petFirst.exception.AuthenticationFailed;
import org.example.petFirst.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtService {
    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final long accessTokenLifetimeSeconds;
    private final long refreshTokenLifetimeSeconds;

    public JwtService(
            @Value("${app.jwt.private-key-path:private.pem}") String privateKeyPath,
            @Value("${app.jwt.public-key-path:public.pem}") String publicKeyPath,
            @Value("${app.jwt.access-token-lifetime-seconds:900}") long accessTokenLifetimeSeconds,
            @Value("${app.jwt.refresh-token-lifetime-seconds:2592000}") long refreshTokenLifetimeSeconds
    ) {
        try {
            this.privateKey = readPrivateKey(Path.of(privateKeyPath));
            this.publicKey = readPublicKey(Path.of(publicKeyPath));
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось загрузить RSA-ключи JWT", e);
        }
        this.accessTokenLifetimeSeconds = accessTokenLifetimeSeconds;
        this.refreshTokenLifetimeSeconds = refreshTokenLifetimeSeconds;
    }

    public String createAccessToken(User user) {
        return createToken(user, "access", accessTokenLifetimeSeconds);
    }

    public String createRefreshToken(User user) {
        return createToken(user, "refresh", refreshTokenLifetimeSeconds);
    }

    public Claims parse(String token) {
        try {
            return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
        }
        catch (Exception e){
           throw new AuthenticationFailed(e.getMessage());
        }
        }

    private String createToken(User user, String type, long lifetimeSeconds) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + lifetimeSeconds * 1000))
                .claim("type", type)
                .claim("role", user.getRole().name())
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }
    public String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен", e);
        }
    }
    public boolean validateRefreshTokenHash(String requestToken, String databaseToken){
        if (requestToken == null || databaseToken == null) {
            return false;
        }
       return MessageDigest.isEqual(
               hashToken(requestToken).getBytes(StandardCharsets.UTF_8),
               databaseToken.getBytes(StandardCharsets.UTF_8)
        );
    }
    private static PrivateKey readPrivateKey(Path path) throws Exception {
        String pem = Files.readString(path).replaceAll("-----BEGIN PRIVATE KEY-----|-----END PRIVATE KEY-----|\\s", "");
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(pem)));
    }

    private static PublicKey readPublicKey(Path path) throws Exception {
        String pem = Files.readString(path).replaceAll("-----BEGIN PUBLIC KEY-----|-----END PUBLIC KEY-----|\\s", "");
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(pem)));
    }
}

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

    public JwtService(
            @Value("${app.jwt.private-key-path:private.pem}") String privateKeyPath,
            @Value("${app.jwt.public-key-path:public.pem}") String publicKeyPath,
            @Value("${app.jwt.access-token-lifetime-seconds:900}") long accessTokenLifetimeSeconds
    ) {
        try {
            this.privateKey = readPrivateKey(Path.of(privateKeyPath));
            this.publicKey = readPublicKey(Path.of(publicKeyPath));
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось загрузить RSA-ключи JWT", e);
        }
        this.accessTokenLifetimeSeconds = accessTokenLifetimeSeconds;
    }

    public Claims parse(String token) {
        try {
            return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
        }
        catch (Exception e){
           throw new AuthenticationFailed(e.getMessage());
        }
        }

    public String createAccessToken(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenLifetimeSeconds * 1000))
                .claim("role", "ROLE_"+ user.getRole().name())
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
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

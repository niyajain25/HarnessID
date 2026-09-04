package com.harness.HarnessId.service;

import com.harness.HarnessId.config.WorkloadTokenProperties;
import com.harness.HarnessId.dto.WorkloadTokenEnrichRequest;
import com.harness.HarnessId.dto.WorkloadTokenRegisterRequest;
import com.harness.HarnessId.dto.WorkloadTokenResponse;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
public class WorkloadTokenService {

    private static final Set<String> RESERVED_CLAIMS = Set.of(
            "iss", "sub", "aud", "exp", "nbf", "iat", "jti"
    );

    private final WorkloadTokenProperties properties;
    private final MACSigner signer;
    private final MACVerifier verifier;

    public WorkloadTokenService(WorkloadTokenProperties properties) {
        this.properties = properties;
        byte[] secret = properties.getSigningSecret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("harnessid.workload-token.signing-secret must be at least 32 bytes");
        }
        try {
            this.signer = new MACSigner(secret);
            this.verifier = new MACVerifier(secret);
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to initialize workload token signer", e);
        }
    }

    public WorkloadTokenResponse register(WorkloadTokenRegisterRequest request) {
        Instant now = Instant.now();
        long ttl = resolveTtl(request.getExpiresInSeconds());
        Instant expiresAt = now.plusSeconds(ttl);
        String jti = UUID.randomUUID().toString();

        JWTClaimsSet.Builder builder = baseClaims(request.getSubject(), request.getAudience(), now, expiresAt, jti);
        applyHarnessScope(builder, request.getAccountIdentifier(), request.getOrgIdentifier(), request.getProjectIdentifier());
        applyCustomClaims(builder, request.getClaims());

        String token = sign(builder.build());
        log.info("Registered workload token jti={} subject={}", jti, request.getSubject());
        return toResponse(token, jti, ttl, expiresAt);
    }

    public WorkloadTokenResponse enrich(WorkloadTokenEnrichRequest request) {
        JWTClaimsSet existing = parseAndVerify(request.getToken());

        Instant now = Instant.now();
        long ttl = resolveTtl(request.getExpiresInSeconds(), existing);
        Instant expiresAt = now.plusSeconds(ttl);
        String jti = UUID.randomUUID().toString();

        String subject = existing.getSubject();
        if (!StringUtils.hasText(subject)) {
            throw new IllegalArgumentException("Existing workload token is missing subject");
        }

        String audience = StringUtils.hasText(request.getAudience())
                ? request.getAudience()
                : firstAudience(existing);

        JWTClaimsSet.Builder builder = baseClaims(subject, audience, now, expiresAt, jti);
        copyNonReservedClaims(builder, existing);
        applyHarnessScope(builder, request.getAccountIdentifier(), request.getOrgIdentifier(), request.getProjectIdentifier());
        applyCustomClaims(builder, request.getClaims());

        String token = sign(builder.build());
        log.info("Enriched workload token previousJti={} newJti={} subject={}", existing.getJWTID(), jti, subject);
        return toResponse(token, jti, ttl, expiresAt);
    }

    private JWTClaimsSet.Builder baseClaims(String subject, String audience, Instant now, Instant expiresAt, String jti) {
        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder()
                .issuer(properties.getIssuer())
                .subject(subject)
                .issueTime(Date.from(now))
                .notBeforeTime(Date.from(now))
                .expirationTime(Date.from(expiresAt))
                .jwtID(jti);
        if (StringUtils.hasText(audience)) {
            builder.audience(audience);
        }
        return builder;
    }

    private void applyHarnessScope(JWTClaimsSet.Builder builder, String accountIdentifier,
                                   String orgIdentifier, String projectIdentifier) {
        if (StringUtils.hasText(accountIdentifier)) {
            builder.claim("accountIdentifier", accountIdentifier);
        }
        if (StringUtils.hasText(orgIdentifier)) {
            builder.claim("orgIdentifier", orgIdentifier);
        }
        if (StringUtils.hasText(projectIdentifier)) {
            builder.claim("projectIdentifier", projectIdentifier);
        }
    }

    private void applyCustomClaims(JWTClaimsSet.Builder builder, Map<String, Object> claims) {
        if (claims == null) {
            return;
        }
        claims.forEach((key, value) -> {
            if (key != null && !RESERVED_CLAIMS.contains(key) && value != null) {
                builder.claim(key, value);
            }
        });
    }

    private void copyNonReservedClaims(JWTClaimsSet.Builder builder, JWTClaimsSet existing) {
        existing.getClaims().forEach((key, value) -> {
            if (!RESERVED_CLAIMS.contains(key) && value != null) {
                builder.claim(key, value);
            }
        });
    }

    private JWTClaimsSet parseAndVerify(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!signedJWT.verify(verifier)) {
                throw new IllegalArgumentException("Workload token signature is invalid");
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expiration = claims.getExpirationTime();
            if (expiration != null && expiration.toInstant().isBefore(Instant.now())) {
                throw new IllegalArgumentException("Workload token has expired");
            }
            return claims;
        } catch (ParseException e) {
            throw new IllegalArgumentException("Workload token is not a valid JWT", e);
        } catch (JOSEException e) {
            throw new IllegalArgumentException("Failed to verify workload token", e);
        }
    }

    private String sign(JWTClaimsSet claimsSet) {
        try {
            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(signer);
            return signedJWT.serialize();
        } catch (JOSEException e) {
            throw new RuntimeException("Failed to sign workload token", e);
        }
    }

    private long resolveTtl(Long requested) {
        if (requested != null && requested > 0) {
            return requested;
        }
        return properties.getDefaultTtlSeconds();
    }

    private long resolveTtl(Long requested, JWTClaimsSet existing) {
        if (requested != null && requested > 0) {
            return requested;
        }
        Date expiration = existing.getExpirationTime();
        Date issuedAt = existing.getIssueTime();
        if (expiration != null && issuedAt != null) {
            long remaining = (expiration.getTime() - issuedAt.getTime()) / 1000;
            if (remaining > 0) {
                return remaining;
            }
        }
        return properties.getDefaultTtlSeconds();
    }

    private String firstAudience(JWTClaimsSet existing) {
        if (existing.getAudience() == null || existing.getAudience().isEmpty()) {
            return null;
        }
        return existing.getAudience().get(0);
    }

    private WorkloadTokenResponse toResponse(String token, String jti, long ttl, Instant expiresAt) {
        return WorkloadTokenResponse.builder()
                .token(token)
                .jti(jti)
                .expiresIn(ttl)
                .expiresAt(expiresAt.getEpochSecond())
                .build();
    }

    public Map<String, Object> parseClaims(String token) {
        return new HashMap<>(parseAndVerify(token).getClaims());
    }
}

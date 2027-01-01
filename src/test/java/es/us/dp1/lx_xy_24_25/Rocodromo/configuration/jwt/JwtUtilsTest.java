package es.us.dp1.lx_xy_24_25.Rocodromo.configuration.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.services.UserDetailsImpl;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

class JwtUtilsTest {

    private static final String SECRET = key(1);

    @Test
    void configuredKeyPreservesIdentityAndValidatesAcrossInstances() {
        JwtUtils issuer = new JwtUtils(SECRET);
        String token = issue(issuer, 60_000);
        JwtUtils verifier = new JwtUtils(SECRET);
        assertThat(verifier.validateJwtToken(token)).isTrue();
        assertThat(verifier.getClaims(token).getSubject()).isEqualTo("test-player");
        assertThat(verifier.getClaims(token).get("userId", Integer.class)).isEqualTo(42);
        assertThat(verifier.getClaims(token).get("authorities")).isEqualTo(List.of("PLAYER"));
        assertThat(new JwtUtils(key(2)).validateJwtToken(token)).isFalse();
    }

    @Test
    void generatedKeysAreIndependentAcrossInstances() {
        JwtUtils issuer = new JwtUtils("");
        String token = issue(issuer, 60_000);
        assertThat(issuer.validateJwtToken(token)).isTrue();
        assertThat(new JwtUtils("").validateJwtToken(token)).isFalse();
    }

    @Test
    void rejectsExpiredMalformedUnsignedAndEmptyTokens() {
        JwtUtils verifier = new JwtUtils(SECRET);
        String expired = issue(verifier, -60_000);
        String unsigned = Jwts.builder().setSubject("test-player").claim("userId", 42).compact();
        assertThat(verifier.validateJwtToken(expired)).isFalse();
        assertThat(verifier.validateJwtToken("not-a-token")).isFalse();
        assertThat(verifier.validateJwtToken(unsigned)).isFalse();
        assertThat(verifier.validateJwtToken("")).isFalse();
    }

    @Test
    void rejectsCorrectlySignedTokenWithoutUserId() {
        String token = Jwts.builder().setSubject("test-player")
                .setExpiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(SignatureAlgorithm.HS512, SECRET).compact();
        assertThat(new JwtUtils(SECRET).validateJwtToken(token)).isFalse();
    }

    private String issue(JwtUtils jwt, int expirationMillis) {
        ReflectionTestUtils.setField(jwt, "jwtExpirationMs", expirationMillis);
        UserDetailsImpl principal = new UserDetailsImpl(42, "test-player", "unused",
                List.of(new SimpleGrantedAuthority("PLAYER")));
        return jwt.generateJwtToken(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private static String key(int value) {
        byte[] bytes = new byte[64];
        Arrays.fill(bytes, (byte) value);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
